## LogisticsApp

LogisticsApp is a JavaFX desktop application for managing drivers, vehicles, depots, deliveries, maintenance, and operational reports. It uses MySQL for persistent data.

## Screenshots

# Dashboard

<img width="952" height="522" alt="Screenshot 2026-12-21 173209" src="https://github.com/user-attachments/assets/25a8321f-5686-4f1f-8fc9-601f99fd8e47" />

# Fleet Management

<img width="959" height="520" alt="Screenshot 2026-12-21 173234" src="https://github.com/user-attachments/assets/dfe04ecf-7769-42c9-8ba6-1df475e2dce5" />

# Driver Management

<img width="959" height="515" alt="Screenshot 2026-12-21 173307" src="https://github.com/user-attachments/assets/0467de05-ebc8-4dce-827f-ab9a404935c0" />

# Trips and Deliveries

<img width="959" height="521" alt="Screenshot 2026-12-21 173400" src="https://github.com/user-attachments/assets/d929e773-cd30-41f8-9d48-83fcad9a743c" />

# Reports and Analytics

<img width="948" height="518" alt="Screenshot 2026-12-21 173346" src="https://github.com/user-attachments/assets/e332db01-1218-4f45-abf9-ee66e937dd99" />

## Project policies

- [License](LICENSE) — MIT License.
- [Security policy](SECURITY.md) — vulnerability reporting guidance.
- [Code of Conduct](CODE_OF_CONDUCT.md) — expectations for project participation.
- [Contributing](CONTRIBUTING.md) — development and pull request guidance.

## Requirements

- JDK 25
- MySQL 8.0 or later
- Windows PowerShell or Command Prompt (the Maven wrapper is included)

## Set up the database

1. Copy the example configuration and edit the local copy:

   ```powershell
   Copy-Item .env.example .env
   ```

   Set `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and `DB_PASSWORD` in `.env`. The checked-in `.env.example` contains placeholders only. `.env` is ignored by Git. Environment variables with the same names override values in the file. Do not surround values with quotes.

2. Install the schema once into a new MySQL instance. From Command Prompt, run:

   ```cmd
   mysql.exe -u root -p < database\logistics.sql
   ```

   The script creates `logistics_db`, the application tables, views, procedures, functions, and delivery-log triggers. Use a MySQL administrator account for this initial setup.

3. Create a least-privilege MySQL account for the app. In a MySQL administrator session, replace the example password and run:

   ```sql
   CREATE USER 'logistics_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_A_UNIQUE_PASSWORD';
   GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE
       ON logistics_db.* TO 'logistics_app'@'localhost';
   ```

   Put the same account and password in `.env`. If MySQL is on another host, update the account host restriction and `DB_HOST` appropriately.

4. Create the first application account in MySQL. There is not yet an in-app user administration screen:

   ```sql
   INSERT INTO logistics_db.users (username, password, role)
   VALUES ('admin', 'REPLACE_WITH_A_TEMPORARY_LOCAL_PASSWORD', 'admin');
   ```

   Use this only to initialize a local/test installation, then sign in with that password. On successful sign-in, the app replaces a legacy plain-text password with a salted PBKDF2-HMAC-SHA256 hash in the existing `users.password` column. Supported roles are `admin`, `inserter`, and `viewer`.

## Run and test

From the repository root:

```powershell
.\mvnw.cmd clean javafx:run
```

Run the unit tests with:

```powershell
.\mvnw.cmd clean test
```

## Project layout

- `src\main\java\com\logisticsapp` — JavaFX application, controllers, database configuration, and password hashing.
- `src\main\resources\com\logisticsapp` — FXML screens and the shared stylesheet.
- `database\logistics.sql` — MySQL schema, views, routines, and triggers.
- `.env.example` — template for local database settings.

## Database compatibility and schema changes

This update makes **no structural database schema changes**. The only change to `database/logistics.sql` is explanatory comments. Existing installations do not need to rerun the schema for the UI or password-hashing updates. The current `VARCHAR(255)` password column can store the new hashes.

Previously stored plain-text passwords remain usable: they are upgraded only after a successful login. Accounts that have not logged in still have their old stored value. Back up the database before deploying any application update, and do not use temporary plain-text account creation for production.

## Changes in this update

- `pom.xml` — configured a current Maven Surefire provider so JUnit 5 tests are discovered and run.
- `pom.xml`, `src\main\java\module-info.java`, and Java/resource source paths — changed the package and module to `com.logisticsapp` and updated FXML, Maven launch, and project references.
- `database/logistics.sql` — clarified the legacy-password upgrade and account-provisioning comments; no DDL changed.
- `src\main\java\com\logisticsapp\LogisticsApp.java` and `ResponsiveLayout.java` — open the application maximized by default and switch the shared screens to compact spacing when the window width drops below 1100 px.
- `src\main\java\com\logisticsapp\LoginController.java` — moved database authentication off the JavaFX UI thread, unified invalid-credential feedback, removed the success popup, and upgrades legacy passwords after successful authentication.
- `src\main\java\com\logisticsapp\PasswordHasher.java` — added salted PBKDF2-HMAC-SHA256 password hashing and legacy-password verification.
- `src\main\java\com\logisticsapp\SvgIcon.java` — added reusable JavaFX vector icons using built-in `SVGPath`, without adding an icon dependency.
- `src\main\java\com\logisticsapp\MainMenuController.java` and `MainMenu.fxml` — added a role-aware operations dashboard, consistent user context, and deny-by-default navigation for unrecognized roles.
- `src\main\java\com\logisticsapp\DriverController.java` and `Driver-Management.fxml` — refreshed the driver directory, filtering/sorting, and administrator-only write actions.
- `src\main\java\com\logisticsapp\FleetController.java` and `Fleet-Management.fxml` — refreshed fleet and maintenance screens and restricted write actions to administrators.
- `src\main\java\com\logisticsapp\TripController.java` and `Trip-Management.fxml` — refreshed delivery/depot workflows, improved dialog layouts, restricted workspace actions by role, and aligned delivery status choices with the database's `Completed` value.
- `src\main\java\com\logisticsapp\ReportsController.java` and `Reports-Screen.fxml` — refreshed the reports dashboard and KPI display; report changes are administrator-only.
- `src\main\resources\com\logisticsapp\Login Screen.fxml` — replaced the starter login layout with a branded sign-in form and inline status feedback.
- `src\main\resources\com\logisticsapp\styles.css` — added shared colors, typography, cards, buttons, focus states, tables, dialog styles, and icon colors.
- `src\test\java\com\logisticsapp\PasswordHasherTest.java` — added tests for correct/wrong passwords and legacy-password upgrade behavior.
- Removed the seven tracked, unreferenced assets `Truck 1.jpg`, `driver2.jpeg`, `fleet.jpg`, `mainmenu2.jpg`, `reports1.jpg`, `trip2.jpg`, and `welcome page.jpg` from the resources image directory.

## Before production use

- Configure TLS for remote MySQL connections. The current JDBC URL is intended for local development and does not enable TLS.
- Add an in-app account-management and secure account-provisioning workflow; initial user provisioning currently requires database access.
- Move the remaining database operations off the JavaFX UI thread and add database-backed integration tests.
- Validate the database script against the exact MySQL server used for deployment, and configure backups, monitoring, and access controls.
