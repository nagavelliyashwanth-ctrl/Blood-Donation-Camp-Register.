import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CampRegisterApp {
    private static final List<DonorRegistration> records = new ArrayList<>();
    private static int nextToken = 1;
    private static final Path WEB = Path.of("web");
    private static final String INLINE_CSS = "*{box-sizing:border-box}"
        + "body{margin:0;background:#eef4f8;color:#18324a;font-family:Arial,Helvetica,sans-serif}"
        + "main{width:min(100% - 32px,760px);margin:40px auto;padding:0 0 32px}"
        + ".eyebrow{color:#07528b;font-size:12px;font-weight:bold;letter-spacing:.12em}"
        + "h1{font-size:clamp(32px,6vw,48px);line-height:1.05;margin:8px 0 18px}"
        + ".notice{padding:14px 16px;border-left:5px solid #d28a18;background:#fff7e8;border-radius:8px;line-height:1.5}"
        + "section{margin-top:18px;padding:22px;background:white;border:1px solid #d8e3eb;border-radius:14px;box-shadow:0 8px 24px #18324a12}"
        + "h2{margin:0 0 16px;font-size:20px}form{display:grid;grid-template-columns:1fr 1fr auto;gap:12px;align-items:end}"
        + "label{display:grid;gap:7px;font-size:14px;font-weight:bold}"
        + "input,select{width:100%;min-height:42px;padding:9px 11px;border:1px solid #c8d6e0;border-radius:8px;font:inherit}"
        + "button{min-height:42px;padding:0 15px;border:0;border-radius:8px;background:#07528b;color:white;font-weight:bold;cursor:pointer}"
        + "button:hover{background:#063f6b}.message{color:#07528b;font-weight:bold}"
        + "table{width:100%;border-collapse:collapse;text-align:left}th,td{padding:10px;border-bottom:1px solid #d8e3eb}th{background:#07528b;color:white}"
        + "@media(max-width:620px){form{grid-template-columns:1fr}section{padding:18px}}";

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = server.getAddress().getPort();
        String url = "http://localhost:" + port + "/";
        server.createContext("/", x -> {
            if (!"GET".equals(x.getRequestMethod())) { send(x, 405, page("Use the form to submit.")); return; }
            sendFile(x, WEB.resolve("index.html"), "text/html; charset=UTF-8");
        });
        server.createContext("/register", x -> register(x));
        server.createContext("/attendance", x -> attendance(x));
        server.start();
        System.out.println("Camp register running at " + url);
        try { if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(URI.create(url)); }
        catch (Exception ignored) { System.out.println("Open " + url + " in your browser."); }
    }

    private static synchronized void register(HttpExchange x) throws IOException {
        if (!"POST".equals(x.getRequestMethod())) { send(x, 405, page("Submit the registration form.")); return; }
        Map<String,String> f = form(x);
        String name = f.getOrDefault("name", "").trim();
        String contact = f.getOrDefault("contact", "").trim();
        if (name.isEmpty() || contact.isEmpty()) { send(x, 400, page("Enter both donor name and contact.")); return; }
        String token = String.format("D%03d", nextToken++);
        records.add(new DonorRegistration(token, name, contact));
        send(x, 200, page("Registered " + escape(name) + " with token " + token + "."));
    }

    private static synchronized void attendance(HttpExchange x) throws IOException {
        if (!"POST".equals(x.getRequestMethod())) { send(x, 405, page("Submit the attendance form.")); return; }
        Map<String,String> f = form(x);
        DonorRegistration record = find(f.getOrDefault("token", "").trim());
        String status = f.getOrDefault("status", "");
        if (record == null) { send(x, 400, page("Token not found. Check the token list.")); return; }
        try { record.updateAttendance(status); }
        catch (IllegalArgumentException e) { send(x, 400, page(e.getMessage())); return; }
        send(x, 200, page("Token " + record.getToken() + " marked " + status + "."));
    }

    private static DonorRegistration find(String token) {
        for (DonorRegistration r : records) if (r.getToken().equalsIgnoreCase(token)) return r;
        return null;
    }

    private static Map<String,String> form(HttpExchange x) throws IOException {
        String body = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String,String> values = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            values.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "");
        }
        return values;
    }

    private static String page(String message) {
        StringBuilder rows = new StringBuilder();
        int present = 0, absent = 0;
        synchronized (records) {
            for (DonorRegistration r : records) {
                if ("Present".equals(r.getStatus())) present++;
                if ("Absent".equals(r.getStatus())) absent++;
                rows.append("<tr><td>").append(r.getToken()).append("</td><td>").append(escape(r.getDonorName()))
                    .append("</td><td>").append(escape(r.getContact())).append("</td><td>").append(r.getStatus()).append("</td></tr>");
            }
        }
        return "<!doctype html><html lang='en'><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<title>Camp Register</title><style>" + INLINE_CSS + "</style><main><p class='eyebrow'>CAMP VOLUNTEER REGISTER</p>"
            + "<h1>Blood Donation Camp Register</h1><p class='notice'>Medical eligibility is decided by qualified camp staff. This register does not assess eligibility.</p>"
            + "<p class='message'>" + escape(message) + "</p><section><h2>Register volunteer</h2><form method='post' action='/register'>"
            + "<label>Name<input name='name' required maxlength='80'></label><label>Contact<input name='contact' required maxlength='80'></label><button>Register and assign token</button></form></section>"
            + "<section><h2>Update attendance</h2><form method='post' action='/attendance'><label>Token<input name='token' required placeholder='D001'></label>"
            + "<label>Status<select name='status'><option>Present</option><option>Absent</option></select></label><button>Save attendance</button></form></section>"
            + "<section><h2>Token list</h2><p>Registered: " + records.size() + " · Present: " + present + " · Absent: " + absent + "</p>"
            + "<table><thead><tr><th>Token</th><th>Name</th><th>Contact</th><th>Status</th></tr></thead><tbody>" + rows + "</tbody></table></section></main></html>";
    }

    private static String escape(String s) { return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;"); }
    private static void sendFile(HttpExchange x, Path p, String type) throws IOException {
        if (!Files.exists(p)) { send(x, 500, page("Web files not found. Start run.bat from the project folder.")); return; }
        x.getResponseHeaders().set("Content-Type", type); byte[] b=Files.readAllBytes(p); x.sendResponseHeaders(200,b.length); x.getResponseBody().write(b); x.close();
    }
    private static void send(HttpExchange x, int code, String body) throws IOException {
        x.getResponseHeaders().set("Content-Type","text/html; charset=UTF-8"); byte[] b=body.getBytes(StandardCharsets.UTF_8); x.sendResponseHeaders(code,b.length); x.getResponseBody().write(b); x.close();
    }
}
