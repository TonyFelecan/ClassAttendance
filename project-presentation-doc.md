# ClassAttendance - SSATR IA 2025

**Student:** Felecan Anton-Vlad  
**Scenario:** 1 - Real-Time Attendance System

---

## Project Overview

This is a web application that allows professors to track student attendance in real time using QR codes. The professor generates a QR code at the start of class, students scan it or enter the code in their browser, and the professor can see who checked in live. The system also keeps a history of attendance for each student.

---

## Key Features

- **Feature 1:** Professors can generate a unique QR code for each class session with a configurable expiration time (default 10 minutes)
- **Feature 2:** Students can check in by scanning the QR code or manually entering the session code in the browser
- **Feature 3:** The professor's dashboard updates in real time showing the attendance count and student names as they check in
- **Feature 4:** Optional geolocation lock — the professor can require students to be physically present within a set distance from the classroom

---

## Technology Stack

### Backend
- Java 21, Spring Boot 4.0.3
- RabbitMQ (message broker for check-in events)
- PostgreSQL 17

### Frontend
- Thymeleaf (HTML templates rendered by the server)
- Bootstrap 5, Bootstrap Icons
- JavaScript (Fetch API, WebSocket/STOMP client)

### Infrastructure
- Docker, Docker Compose
- Maven

### Additional Tools/Libraries
- ZXing 3.5.3 — QR code image generation
- Lombok — reduces boilerplate Java code
- SockJS + STOMP.js — real-time WebSocket communication in the browser
- Spring WebSocket — server-side WebSocket support

---

## System Architecture

### High-Level Architecture

```
  Professor Browser                Student Browser
        │                                │
        │  HTTP / WebSocket              │  HTTP
        ▼                                ▼
┌───────────────────────────────────────────────┐
│           Spring Boot Application             │
│                                               │
│  Controllers → Services → Repositories        │
└──────────────┬────────────────┬───────────────┘
               │                │
        ┌──────▼──────┐  ┌──────▼──────┐
        │ PostgreSQL  │  │  RabbitMQ   │
        └─────────────┘  └─────────────┘
```

### Main Components

- **ProfessorController:** Handles requests to generate QR codes, view sessions and see who checked in
- **StudentController:** Handles the check-in request and returns the attendance history for a student
- **AttendanceService:** Contains all the business logic — validates the session code, checks expiration, validates GPS location, saves the attendance record and sends real-time updates
- **QRCodeService:** Generates the QR code image (PNG encoded as Base64) using the ZXing library
- **MessagingService:** Publishes a message to RabbitMQ every time a student checks in
- **WebController:** Serves the HTML pages (professor dashboard, student check-in, history)

---

## Data Flows

### Student Check-In Flow

1. Student opens the check-in page (either by scanning the QR code or navigating to the URL)
2. The browser optionally captures the student's GPS coordinates
3. Student submits the session code and their student ID or email
4. The request is sent to `POST /api/student/attendance/checkin`
5. The backend validates the session (not expired, student not already checked in, GPS within allowed radius if enabled)
6. The attendance record is saved to the database
7. A message is published to RabbitMQ (`attendance.updates` queue)
8. A WebSocket message is pushed to the professor's live dashboard via `/topic/attendance/{sessionId}`
9. The professor's page updates the counter and list without refreshing

---

## Simulations and Simplifications

- QR code scanning is simulated — students enter the session code manually in a text field or open the URL that the QR encodes
- There is no mobile app — a responsive web page works in the phone browser instead
- GPS location is read from the browser's Geolocation API; in a real system a dedicated mobile app would provide more accurate indoor positioning
- There is no university login system — students identify themselves by entering their student ID or institutional email
- RabbitMQ messages are published but there is no consumer service yet — the queue is there to demonstrate the integration

---

## Screenshots

### Professor Dashboard
![Professor Dashboard](screenshots/LiveAttendance.png)

### QR Code Generation
![QR Code Generation](screenshots/QRCode.png)

### Live Attendance Monitoring
![Live Attendance Monitoring](screenshots/LiveAttendance.png)

### Student Check-In Page
![Student Check-In Page](screenshots/StudentDashboard.png)

### Student Attendance History
![Student Attendance History](screenshots/AttendanceHistory.png)

---

## Database Schema

The application uses four tables:

- **courses** — stores course code, name and professor name
- **students** — stores student ID, first name, last name and email
- **attendance_sessions** — one record per class session; stores the session code, expiration time, active status and optional GPS coordinates for the geolocation lock
- **attendances** — one record per student per session (unique constraint prevents duplicates); stores the check-in timestamp

```
courses (id, course_code, course_name, professor_name)
    │
    └──< attendance_sessions (id, course_id, session_code, start_time, expiration_time,
                               active, latitude, longitude, allowed_radius_meters)
                │
                └──< attendances (id, session_id, student_id, check_in_time, device_info)
                                        │
students (id, student_id, first_name, last_name, email) ──────────────────────────┘
```

---

## Running the Application

### Prerequisites
- Java 21 or higher
- Docker and Docker Compose
- Maven 3.8+

### Setup Instructions

1. Clone the repository
```bash
git clone [repository-url]
cd ClassAttendance
```

2. Start infrastructure services
```bash
docker-compose up -d
```

3. Build the application
```bash
mvn clean install
```

4. Run the application
```bash
mvn spring-boot:run
```

> **Note:** The project uses `spring-boot-docker-compose`, so if Docker is running, step 2 is optional — Spring Boot will start the containers automatically.

5. Access the application
   - Web Interface: http://localhost:8080
   - Professor Dashboard: http://localhost:8080/professor
   - Student Check-In: http://localhost:8080/student
   - RabbitMQ Management: http://localhost:15672 (user: `myuser`, password: `secret`)

### Demo Students (pre-loaded on first start)

| Student ID | Email |
|---|---|
| STU001 | doe.john@student.utcluj.ro |
| STU002 | smith.jane@student.utcluj.ro |
| STU003 | wilson.bob@student.utcluj.ro |
| STU004 | brown.alice@student.utcluj.ro |

---

## Challenges and Solutions

**Challenge 1: Preventing duplicate check-ins**
Solution: Added a unique constraint on `(session_id, student_id)` in the database so the same student cannot check in twice to the same session. The service also checks for an existing record before saving.

**Challenge 2: Testing QR code scanning without a dedicated scanner**
Solution: Each session has a unique text code that students can type manually. I also opened port 8080 on my local machine so I could test the check-in flow from my phone browser by scanning the QR code with the camera app and opening the URL directly.

**Challenge 3: Slow development due to high resource usage**
Solution: Running Docker and the IDE at the same time used a lot of memory and CPU. I fixed this by limiting Docker to 2 CPUs and 4 GB RAM in the Docker Desktop settings, which made the machine more responsive during development.

---

## Future Improvements


1. **Real QR code scanning in the browser** — instead of typing the code manually, students could use their phone camera directly on the check-in page with a JavaScript scanning library
2. **Attendance export** — professors could download a CSV or PDF of the attendance list for a session, which would be useful for grading or record keeping
3. **Deploy to the cloud** — right now the app only runs locally; hosting it online would mean no setup is needed and it could be used from any device
4. **Student accounts with login** — instead of just typing a student ID, students would log in with a username and password so attendance records are more trustworthy
