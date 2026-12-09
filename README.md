# MentorNet: Online Student Mentoring System

MentorNet is a capstone-sized mentoring portal built as a conventional Spring Boot MVC/REST application. The backend uses Spring Web, Spring Data JPA, and Hibernate; the UI is a responsive static HTML/CSS/vanilla JavaScript client that calls the REST API with `fetch`; MySQL stores users, mentor/student mappings, sessions, and goals.

## Features

- Role-aware Student, Faculty Mentor, and Administrator dashboards with live counts.
- Student and mentor self-registration. New profiles are saved to MySQL and shown in the shared community and mentor directory.
- Students browse eight seeded faculty mentors across Computer Science, Data Science, AI / ML, and Career Planning, request sessions, and track request status.
- Mentors accept or reschedule requests, complete approved sessions, and leave private session notes for the student.
- Students track dated academic goals. Mentors can review their mentees' goal completion progress.
- Administrators can view the community directory and all sessions.
- Students and mentors can open video calls from mentor cards or session rows, with camera/microphone controls, screen sharing, call duration, and a waiting preview.
- Mentors receive live incoming-call prompts and session-request updates while signed in; invitations can wait for an offline participant to return.
- Responsive layout with a narrow-screen navigation drawer.

## Requirements

- Java 17 or newer
- Maven 3.8+ (or use the Maven wrapper if you add one)
- MySQL 8.0+

## Run locally

1. Create a database and a MySQL account with permission to create and modify tables. For example:

   ```sql
   CREATE DATABASE mentornet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Configure the connection. The defaults in `src/main/resources/application.properties` target `localhost:3306`, database `mentornet`, user `root`, and an empty password. Override them with environment variables:

   **PowerShell**

   ```powershell
   $env:DB_URL = "jdbc:mysql://localhost:3306/mentornet?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your-mysql-password"
   ```

   Or edit `spring.datasource.url`, `spring.datasource.username`, and `spring.datasource.password` in `application.properties`.

3. From the project directory, start Spring Boot:

   ```bash
   mvn spring-boot:run
   ```

4. Open [http://localhost:8080](http://localhost:8080). On first launch, `schema.sql` creates the relational schema and `data.sql` inserts demo records. The schema is also declared by JPA entities and checked with Hibernate's `ddl-auto=validate`.

## Publish a link that works from anywhere (Railway)

This repository includes a `Dockerfile` for deployment. Railway can host the Spring Boot app, a MySQL database, a public HTTPS domain, and the WebSocket signaling endpoint used by calls. You need to sign in to Railway and connect a GitHub repository; I cannot create a public deployment or account on your behalf from this project folder.

1. Put this project folder in a GitHub repository. In GitHub, choose **New repository**, create a private repository, then upload the contents of this folder (the `pom.xml`, `Dockerfile`, and `src` folder must be at the repository root). Do not upload passwords or other secrets.
2. Sign in at [Railway](https://railway.com/), choose **New Project → Deploy from GitHub repo**, and select that repository. Railway detects the Dockerfile and builds the app.
3. Add a MySQL service to the same Railway project using **New → Database → MySQL**.
4. In the app service's **Variables**, add these values. Use Railway's **Add Reference** picker for the MySQL host, port, database, username, and password so the values stay private:

   | Variable | Value |
   |---|---|
   | `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=true&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
   | `DB_USERNAME` | reference the MySQL service's `MYSQLUSER` |
   | `DB_PASSWORD` | reference the MySQL service's `MYSQLPASSWORD` |

   If Railway named the database service something other than `MySQL`, choose its actual name in the variable reference picker. `PORT` is supplied by Railway and read automatically by the app.
5. Wait for the deployment to finish. In the app service, open **Settings → Networking → Public Networking → Generate Domain**. Open the generated `https://…up.railway.app` address.
6. Test sign-in, create a separate student and mentor account, and join the same call room from two devices. Approve camera/microphone permissions on both devices. Keep the project and database services running while you use the site.

Railway provides HTTPS for its generated public domain and supports WebSocket traffic, which enables browser camera access and the app's signaling connection. WebRTC media still connects peer-to-peer; some strict networks may need a TURN relay. Hosting may require a paid Railway plan or billing setup; review current plan limits before deploying.

**Important:** this is a student demonstration, not a secure public service. The current sample login stores demonstration passwords as plain text and does not implement production authorization. Use fake/demo data only; do not publish real student records or reuse personal passwords. Before real users, add Spring Security, password hashing, authorization checks for every API, and a secure deployment policy.

### Zero-cost demo alternative (Render + TiDB Cloud Starter)

The repository also includes `render.yaml` for a free Render web service. Create a MySQL-compatible TiDB Cloud Starter database, keep its monthly spending limit at zero, and use its connection host, database, user, and password as Render service variables. Set `DB_URL` to `jdbc:mysql://<host>:4000/<database>?sslMode=VERIFY_IDENTITY&enabledTLSProtocols=TLSv1.2,TLSv1.3&serverTimezone=UTC`, then set `DB_USERNAME` and `DB_PASSWORD` from TiDB's connection dialog. TiDB Cloud Starter requires TLS and documents this JDBC approach.

Render's free web service sleeps after 15 minutes without traffic and takes about a minute to wake. It supports WebSockets, but this option is suitable for a capstone demo rather than an always-on service. Keep the Render plan free and do not add a payment method if you must avoid charges; free quotas can pause service when exhausted.

## Open and run in Visual Studio Code

1. Install the recommended **Extension Pack for Java** when VS Code offers it. If you installed Maven or changed Windows `Path` while VS Code was open, close and reopen VS Code first.
2. Choose **File → Open Folder…** and select this `MentorNet-VSCode` folder (the one containing `pom.xml`). Wait for Maven dependencies to finish resolving.
3. Start the MySQL80 service.
4. Choose **Terminal → Run Task… → MentorNet: Run (MySQL)**. The task asks for the MySQL root password in a masked prompt, then runs `mvn spring-boot:run` with the database environment variables for that launch.
5. Keep the task terminal running and open [http://localhost:8080](http://localhost:8080) in your desktop browser.

You can also use the VS Code terminal directly: run `mvn spring-boot:run` from this folder after setting `DB_USERNAME` and `DB_PASSWORD` in that terminal.

## Video call demo

The “Call mentor”, “Call student”, and “Join video” buttons open the 1-on-1 call screen. It requests camera and microphone access; allow it in the browser prompt. Calls use WebRTC and the Spring WebSocket signaling endpoint, so a student and mentor can join the same room from separate devices that can reach the server. For remote-device camera access, serve the app from a trusted HTTPS address; browsers normally block camera and microphone access on a plain HTTP LAN address. If no participant joins, a labeled animated preview remains visible. Networks with strict NAT or firewalls may also require a TURN relay.

## Demo accounts

All seeded accounts use the demonstration password `mentor123`.

| Role | Email | Example workflows |
|---|---|---|
| Student | `student@mentornet.edu` | Book sessions, add goals, review mentor notes |
| Faculty Mentor | `mentor@mentornet.edu` | Accept/reschedule/complete sessions, review mentee goals |
| Administrator | `admin@mentornet.edu` | View directory and all sessions |

There is also a second student account: `nisha@mentornet.edu`.

The seeded mentor accounts all use `mentor123`: `mentor@mentornet.edu`, `p.nair@mentornet.edu`, `v.desai@mentornet.edu`, `s.qureshi@mentornet.edu`, `r.kulkarni@mentornet.edu`, `k.rao@mentornet.edu`, `a.bose@mentornet.edu`, and `a.menon@mentornet.edu`. Choose the Faculty Mentor role at sign-in; change the email field to try another mentor.

New users can select **Create an account** on the sign-in page. Choose Student or Mentor, enter a name, email, password of at least 8 characters, and department. The account is stored in MySQL and appears in the community directory; new mentors also appear in the mentor directory.

## Project structure

```text
src/main/java/com/mentornet/
  MentorNetApplication.java
  controller/ApiController.java       # REST endpoints and request DTOs
  controller/CallSignalingHandler.java # Relays WebRTC signaling within a call room
  config/WebSocketConfig.java         # Registers the call signaling endpoint
  model/                               # JPA entities and role/status enums
  repository/                          # Spring Data query interfaces
  service/MentorNetService.java        # Role checks and workflow rules
src/main/resources/
  application.properties
  schema.sql                           # MySQL DDL, keys, checks, indexes
  data.sql                             # Idempotent demonstration records
  static/index.html                    # Complete client: HTML, CSS, vanilla JS, WebRTC call UI
 .vscode/
   extensions.json                    # Recommends Java tooling
   tasks.json                          # Run task with a masked MySQL password prompt
```

## API overview

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/login` | Validate demo account and selected role |
| POST | `/api/auth/register` | Create a Student or Mentor account |
| GET | `/api/users` | List safe community profiles |
| GET | `/api/dashboard/{userId}` | Role-specific dashboard data and statistics |
| GET | `/api/mentors` | List faculty mentors |
| GET | `/api/mentors/{id}/mentees` | List a mentor's mapped students |
| GET | `/api/students/{id}/goals` | Read a student's goals (used by mentee progress view) |
| POST | `/api/sessions` | Create a pending mentoring request |
| PATCH | `/api/sessions/{id}` | Accept, reschedule, or complete a session with a note |
| POST | `/api/goals` | Create a student's goal |
| PATCH | `/api/goals/{id}` | Mark a goal complete or in progress |

## Database design

`users` stores all three account roles. `mentorship_mappings` links a mentor and a student with a unique pair constraint. `sessions` links both participants and records date, agenda, lifecycle status, and feedback. `goals` belongs to a student and stores its target date and progress status. Foreign keys protect participant references; indexes support mentor status queues, student timelines, and goal lists.

## Share the project and try a call on another laptop

1. Copy `MentorNet-Capstone-Final.zip` to the other laptop and extract it.
2. Install Java 17+, Maven, and MySQL 8+ on the other laptop. Open the extracted `MentorNet-Capstone-Final` folder in VS Code.
3. Start the application and MySQL on the laptop hosting the server. Both devices must be able to reach that host. Allow port 8080 only on a trusted network.
4. For actual camera calls across devices, open the server through a trusted HTTPS address, such as a temporary HTTPS tunnel. Browsers normally block camera and microphone access at a plain `http://<LAN-IP>:8080` address. Both users must join the same mentor pair or session room.
5. Allow camera and microphone access on both devices. A restrictive firewall or NAT may also require a TURN relay.

Copying the project does not copy the MySQL account data. Use the running host application and its database for the test; the second laptop should open the host's application URL.

### Open it on another laptop on the same Wi-Fi

The application listens on the host laptop's network interfaces. Start MySQL and the VS Code run task on the host laptop, keep the task terminal open, then run `ipconfig` there and find the Wi-Fi adapter's **IPv4 Address**. On the other laptop, open `http://<that-IPv4-address>:8080` while both laptops are on the same trusted network. If Windows Firewall prompts on the host, allow Java/Maven on **Private networks**. This LAN address lets the other laptop load the site and connect to the API and WebSocket relay. Browsers block camera/microphone on plain HTTP LAN addresses; actual video capture across laptops still requires a trusted HTTPS URL. For a link that works outside your Wi-Fi, deploy the app to a public host or run an HTTPS tunnel to the host laptop.

## Notes for a presentation

- Controllers translate HTTP requests into service calls and response DTO-shaped maps; business validation lives in `MentorNetService` rather than in the browser.
- Repositories express query intent using Spring Data method names. JPA entity relationships define the foreign keys and Hibernate validates the hand-written schema at startup.
- The client keeps only the current demonstration identity in `sessionStorage`; REST calls include that user's numeric ID. This keeps the academic sample easy to follow, but it is **not an authentication/security design for deployment**. A production version should use Spring Security, hashed passwords, server-side authorization/session or token management, CSRF controls, and validated DTOs.
- `schema.sql` and `data.sql` are intended for a fresh demo database. If the schema changes after startup, use a disposable database or update the DDL and seed data deliberately.


