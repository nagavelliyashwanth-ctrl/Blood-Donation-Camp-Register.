public class DonorRegistration {
    private final String token;
    private final String donorName;
    private final String contact;
    private String status;

    public DonorRegistration(String token, String donorName, String contact) {
        this.token = token;
        this.donorName = donorName;
        this.contact = contact;
        this.status = "Registered";
    }

    public String getToken() { return token; }
    public String getDonorName() { return donorName; }
    public String getContact() { return contact; }
    public String getStatus() { return status; }

    public void updateAttendance(String newStatus) {
        if (!"Present".equals(newStatus) && !"Absent".equals(newStatus)) {
            throw new IllegalArgumentException("Choose Present or Absent.");
        }
        status = newStatus;
    }
}
