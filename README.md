# Student Course Registration System

COMP 228 Java Programming, Final Practical Exam (Fall 2026). Tolga Unal.

A JavaFX desktop application. An administrator can register a student in a course and
view all registrations. The data is saved in a MySQL database with JDBC.

## Requirements

- JDK 25 (compiler compliance 25)
- JavaFX SDK 25 (https://gluonhq.com/products/javafx/)
- MySQL Server and MySQL Workbench
- MySQL Connector/J (JDBC driver jar)
- Eclipse IDE. This is not a Maven or Gradle project.

## Setup

1. **Database:** open `database.sql` in MySQL Workbench and run it. It creates the database
   `college_registration` and the table `registrations`.
2. **Password:** copy `db.properties.example` to `db.properties` in the project folder and
   write your MySQL root password in it. `db.properties` is in `.gitignore`, so the password
   is not in this repository.
3. **Libraries:** in Eclipse, right click the project > Build Path > Configure Build Path >
   Libraries. The jar paths in `.classpath` are from my computer, so you may need to add
   them again:
   - **Modulepath:** Add External JARs > all jars in `javafx-sdk-25/lib`
   - **Classpath:** Add External JARs > `mysql-connector-j-<version>.jar`
4. **Run:** right click `src/application/Main.java` > Run As > Java Application.
   On macOS, if the window does not open: Run Configurations > Main > Arguments >
   uncheck "Use the -XstartOnFirstThread argument".

## Project structure

| File | What it does |
|---|---|
| `src/application/Main.java` | JavaFX window. `BorderPane` is the main layout, `GridPane` holds the form. Button events with `setOnAction()`, input validation and exception handling. |
| `src/application/Registration.java` | Model class for one registration (getters are used by the `TableView`). |
| `src/application/RegistrationDao.java` | JDBC: `INSERT` and `SELECT` with `PreparedStatement`, resources closed with try-with-resources. |
| `src/application/LoadRegistrationsTask.java` | Implements `Runnable`. Runs the `SELECT` on a background thread and updates the UI with `Platform.runLater()`. |
| `src/application/Database.java` | Opens the JDBC connection. Reads the password from `db.properties`. |
| `src/module-info.java` | Requires `javafx.controls` and `java.sql`. |
| `database.sql` | Database creation script. |

## How to test

- Click **Register Student** with an empty form: a red validation message is shown.
- Fill in all fields and click **Register Student**: a green confirmation is shown.
- Click **View Registrations**: the records are loaded in the background and shown in the table.
- Stop the MySQL server and click a button: a database error message is shown and the
  application keeps running.
