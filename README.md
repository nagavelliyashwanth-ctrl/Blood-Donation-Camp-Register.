# Blood Donation Camp Register

**Course:** ACSE01 - Object Oriented Programming  
**Hackathon theme:** Health and Wellness  
**Submission:** Individual participant

## Project overview

The Blood Donation Camp Register is a small local application for registering volunteers and recording camp attendance. It assigns each volunteer a token and displays the registration list with attendance totals.

**Medical eligibility is decided by qualified camp staff. This application does not assess or determine eligibility.**

## Features

- Register a volunteer using their name and contact details.
- Automatically assign sequential tokens such as `D001`, `D002`, and `D003`.
- Update a volunteer's attendance to Present or Absent using their token.
- Display the token list and total registration, present, and absent counts.
- Validate required fields and show a message when a token cannot be found.

## Java and OOP design

- `DonorRegistration` represents one volunteer. It stores the token, donor name, contact details, and attendance status in private fields.
- `CampRegisterApp` runs the local web server, assigns tokens, stores registration objects in an `ArrayList`, updates attendance, and displays the summary.
- `web/index.html` contains the page and its CSS inside an inline `<style>` block, so the page does not depend on a separate stylesheet file.
- Constructors initialize each registration. Methods provide access to donor details and validate attendance updates.
- Conditional checks validate required form entries and the selected attendance status.

## Requirements

- Windows
- Java Development Kit (JDK) 11 or later

No database, external API, or cloud service is used. Registration data is stored in memory and is cleared when the program stops.

## Run the project

1. Extract the project ZIP.
2. Keep the `web` folder beside the Java files. The page styling is embedded in `web/index.html`.
3. Double-click `run.bat`.
4. The launcher compiles the Java files and starts the local application. It opens a browser page automatically; if it does not, use the URL printed in Command Prompt.
5. Keep the Command Prompt window open while using the register. Press Ctrl+C to stop the app.

To run from Command Prompt manually, open the project folder and enter:

```cmd
javac -encoding UTF-8 DonorRegistration.java CampRegisterApp.java
java CampRegisterApp
```

## Demo example

Register a volunteer named Asha with contact details. The application assigns token `D001` and sets the initial status to Registered. Mark `D001` as Present to see the token status and attendance summary update.

## Assumptions and limitations

- Token numbers start at `D001` each time the application starts.
- The register is a demonstration prototype; it does not save data after the application closes.
- The application records attendance only. Qualified camp staff make all medical eligibility decisions.
