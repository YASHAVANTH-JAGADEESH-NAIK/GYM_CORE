# Gym Core — Spring Boot Gym Management

A simple, mobile-friendly gym management web application built with Spring Boot, Thymeleaf and MySQL.

## Features

- Separate admin login protected with Spring Security and BCrypt password storage.
- Dashboard showing total, active, expired and paused members, members expiring in the next 7 days, and today's check-ins.
- Add gym members with name, phone, email, plan, start date and membership duration.
- Automatically generate a unique 8-digit attendance code and a QR code for each member.
- Member scans the QR code with a phone camera, confirms their details and submits attendance. They can also enter the 8-digit code manually.
- Attendance code validation checks the member's status and expiry date every time.
- One attendance entry per member per day.
- Renew membership for 30, 90, 180 or 365 days. Renewal activates the member and generates a new attendance code, invalidating the old one.
- Pause/reactivate attendance access while the membership remains valid.
- Reports with date range and member search filters, plus CSV export.
- Responsive layout for desktop, tablet and mobile screens.

## Requirements

- Java 17 or later
- Maven 3.6.3 or later
- MySQL 8.0 or later

## 1. Create the database

Run this in MySQL Workbench or the MySQL command line:

```sql
CREATE DATABASE gym_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

The application also has `createDatabaseIfNotExist=true` in its default JDBC URL, so the database can be created automatically when the MySQL user has permission to create databases.

## 2. Configure the application

The app reads these environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/gym_management?...` | MySQL JDBC URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | empty | MySQL password |
| `APP_ADMIN_USERNAME` | `admin` | Initial admin username |
| `APP_ADMIN_PASSWORD` | `ChangeMe@123` | Initial admin password |
| `GYM_NAME` | `GYM CORE` | Name displayed in the application |
| `APP_PUBLIC_URL` | `http://localhost:8080` | Public URL embedded in generated QR codes |
| `PORT` | `8080` | Web server port |

**Important:** Change `APP_ADMIN_PASSWORD` before the first run. The initial admin account is created only when the `gym_admins` table is empty. Changing the environment variable later does not automatically change an existing admin password.

### Windows PowerShell example

Adjust the MySQL password and gym name, then run these commands in the project folder:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_mysql_password"
$env:APP_ADMIN_USERNAME = "admin"
$env:APP_ADMIN_PASSWORD = "Choose-A-Strong-Password"
$env:GYM_NAME = "YOUR GYM NAME"
$env:APP_PUBLIC_URL = "http://localhost:8080"
mvn spring-boot:run
```

### Linux / macOS example

```bash
export DB_USERNAME=root
export DB_PASSWORD='your_mysql_password'
export APP_ADMIN_USERNAME=admin
export APP_ADMIN_PASSWORD='Choose-A-Strong-Password'
export GYM_NAME='YOUR GYM NAME'
export APP_PUBLIC_URL='http://localhost:8080'
mvn spring-boot:run
```

## 3. Open the application

Open [http://localhost:8080](http://localhost:8080).

- Admin login: `http://localhost:8080/login`
- Member attendance: `http://localhost:8080/attendance`

Use the admin username and password configured above.

## 4. Let members scan QR codes using their phones

The QR code opens the attendance page using `APP_PUBLIC_URL`. For a phone to open the page while the app is running on your computer:

1. Connect the phone and computer to the same Wi-Fi network.
2. Find the computer's local IPv4 address (`ipconfig` on Windows).
3. Start the application with `APP_PUBLIC_URL` set to that address, for example:

```powershell
$env:APP_PUBLIC_URL = "http://192.168.1.20:8080"
mvn spring-boot:run
```

4. Open `http://192.168.1.20:8080` on the phone once to confirm that it can reach the app.
5. Generate or reopen the member QR code from the admin member profile.

Replace the example address with the computer's actual local IP. Windows Firewall may ask you to allow Java on private networks. For an internet-hosted deployment, set `APP_PUBLIC_URL` to the real HTTPS domain.

## 5. Build an executable JAR

```bash
mvn clean package
java -jar target/gym-management-1.0.0.jar
```

## MySQL using Docker (optional)

If you prefer to start a separate MySQL instance using Docker, use:

```bash
docker compose up -d
```

The supplied `docker-compose.yml` creates a MySQL database named `gym_management` on port `3306`. The default example credentials are for local development only; change them before use.

## Important behaviour

- Membership is valid through the `Valid until` date, inclusive. It expires from the following day.
- An expired or paused membership cannot record attendance.
- Renewing a membership generates a different code. The previous code will no longer work.
- A member can check in once per calendar day (India time, `Asia/Kolkata`).
- The QR code is a convenient link to the attendance page; the server still validates the code, membership status and expiry before recording attendance.
- The app does not process payments. The admin records a recharge by choosing a renewal period.

## Production checklist

Before making the application publicly accessible, use a strong admin password, configure HTTPS, set `APP_PUBLIC_URL` to the HTTPS domain, restrict database access, and arrange automated database backups. The included Hibernate `ddl-auto=update` setting is convenient for a first local setup; use a managed schema migration approach for a production deployment.
