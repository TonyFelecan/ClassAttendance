# Class Attendance System

A real-time classroom attendance tracking system using QR codes, built with Spring Boot, RabbitMQ, WebSocket, and PostgreSQL.

## 🌟 Features

### Professor Interface
- ✅ Generate unique QR codes for each class session
- ✅ QR codes contain: timestamp and course ID
- ✅ Set expiration time for QR codes (default: 10 minutes)
- ✅ View real-time attendance count and student list
- ✅ Live updates via WebSocket
- ✅ Session management (activate/deactivate)

### Student Interface
- ✅ Scan QR code to mark attendance
- ✅ Receive confirmation of successful check-in
- ✅ View personal attendance history
- ✅ Simple and intuitive interface

### System Features
- ✅ QR codes automatically expire after specified time
- ✅ Real-time attendance counter visible to professor
- ✅ Handles concurrent student check-ins
- ✅ Prevents duplicate attendance marking
- ✅ RabbitMQ messaging for scalability
- ✅ WebSocket for real-time updates

## 🛠️ Technology Stack

### Backend
- **Java 21**
- **Spring Boot 4.0.3**
- **Spring Data JPA** (PostgreSQL)
- **Spring AMQP** (RabbitMQ)
- **Spring WebSocket** (Real-time updates)
- **Maven** (Build tool)

### Frontend
- **Thymeleaf** (Template engine)
- **HTML/CSS/JavaScript**
- **SockJS + STOMP** (WebSocket client)

### Infrastructure
- **Docker & Docker Compose** (PostgreSQL & RabbitMQ)
- **PostgreSQL** (Database)
- **RabbitMQ** (Message broker with management UI)

### Additional Libraries
- **ZXing** (QR code generation)
- **Lombok** (Code simplification)

## 📋 Prerequisites

1. **Java 21** or higher
2. **Docker Desktop** (for PostgreSQL and RabbitMQ)
3. **Maven** (included via Maven Wrapper)

## 🚀 Getting Started

### 1. Start Docker Containers

```powershell
# Navigate to project directory
cd C:\Users\NADMIN\IdeaProjects\ClassAttendance

# Start PostgreSQL and RabbitMQ
docker compose up -d
```

This will start:
- **PostgreSQL** on port `5432`
- **RabbitMQ** on port `5672`
- **RabbitMQ Management UI** on port `15672` (http://localhost:15672)
  - Username: `myuser`
  - Password: `secret`

### 2. Build the Application

```powershell
# Clean and build
./mvnw.cmd clean package -DskipTests
```

### 3. Run the Application

```powershell
# Run Spring Boot application
./mvnw.cmd spring-boot:run
```

Or run the JAR file:

```powershell
java -jar target/ClassAttendance-0.0.1-SNAPSHOT.jar
```

### 4. Access the Application

Open your browser and navigate to:
- **Home Page**: http://localhost:8080
- **Professor Dashboard**: http://localhost:8080/professor
- **Student Dashboard**: http://localhost:8080/student

## 📱 How to Use

### For Professors

1. Go to http://localhost:8080/professor
2. Select a course from the dropdown
3. Set expiration time (1-60 minutes)
4. Click "Generate QR Code"
6. Display the QR code to students
7. Click "View Live Attendance" to monitor check-ins in real-time

### For Students

1. Go to http://localhost:8080/student
2. Enter your Student ID (use: STU001, STU002, STU003, or STU004 for demo)
3. Copy the entire QR code data from professor's screen
4. Paste into "Session Code" field
5. Click "Check In"
6. View your attendance history anytime

## 🗄️ Sample Data

The application comes pre-loaded with sample data:

### Courses
- **CS101** - Introduction to Computer Science (Dr. Smith)
- **MATH201** - Calculus II (Dr. Johnson)
- **ENG102** - English Composition (Prof. Williams)

### Students
- **STU001** - John Doe (john.doe@university.edu)
- **STU002** - Jane Smith (jane.smith@university.edu)
- **STU003** - Bob Wilson (bob.wilson@university.edu)
- **STU004** - Alice Brown (alice.brown@university.edu)

## 🔌 API Endpoints

### Professor API
```
POST   /api/professor/sessions/generate          - Generate QR code
GET    /api/professor/sessions/{id}              - Get session details
GET    /api/professor/sessions/{id}/attendances  - Get session attendances
POST   /api/professor/sessions/{id}/deactivate   - Close session
```

### Student API
```
POST   /api/student/attendance/checkin           - Check in to class
GET    /api/student/attendance/history/{id}      - Get attendance history
```

### WebSocket
```
STOMP  /ws-attendance                            - WebSocket endpoint
Topic  /topic/attendance/{sessionId}             - Real-time attendance updates
```

## 🐳 Docker Services

### PostgreSQL
```yaml
Database: mydatabase
Username: myuser
Password: secret
Port: 5432
```

### RabbitMQ
```yaml
Username: myuser
Password: secret
AMQP Port: 5672
Management UI: http://localhost:15672
Queue: attendance.updates
```

## 📊 Database Schema

```
courses
  ├─ id (PK)
  ├─ course_code (UNIQUE)
  ├─ course_name
  └─ professor_name

students
  ├─ id (PK)
  ├─ student_id (UNIQUE)
  ├─ first_name
  ├─ last_name
  └─ email (UNIQUE)

attendance_sessions
  ├─ id (PK)
  ├─ course_id (FK)
  ├─ session_code (UNIQUE)
  ├─ start_time
  ├─ expiration_time
  ├─ active
  └─ created_at

attendances
  ├─ id (PK)
  ├─ session_id (FK)
  ├─ student_id (FK)
  ├─ check_in_time
  └─ device_info
  └─ UNIQUE(session_id, student_id)
```

## 🔧 Configuration

Edit `src/main/resources/application.properties` to customize:

```properties
# Server Port
server.port=8080

# QR Code Expiration
attendance.qr.default-expiration-minutes=10

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/mydatabase
spring.datasource.username=myuser
spring.datasource.password=secret

# RabbitMQ Configuration
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=myuser
spring.rabbitmq.password=secret
```

## 🧪 Testing the Application

### Test QR Code Generation
```bash
curl -X POST http://localhost:8080/api/professor/sessions/generate \
  -H "Content-Type: application/json" \
  -d '{
    "courseId": 1,
    "expirationMinutes": 10
  }'
```

### Test Student Check-in
```bash
curl -X POST http://localhost:8080/api/student/attendance/checkin \
  -H "Content-Type: application/json" \
  -d '{
    "sessionCode": "YOUR_SESSION_CODE",
    "studentId": "STU001",
    "deviceInfo": "Test Device"
  }'
```

## 🐛 Troubleshooting

### Docker containers not starting
```powershell
# Check Docker Desktop is running
docker --version

# View logs
docker compose logs

# Restart containers
docker compose down
docker compose up -d
```

### Port already in use
If port 8080 is already in use, change it in `application.properties`:
```properties
server.port=8081
```

### Database connection errors
Ensure PostgreSQL container is running:
```powershell
docker ps | Select-String postgres
```

### RabbitMQ connection errors
Check RabbitMQ container status:
```powershell
docker ps | Select-String rabbitmq
```

## 📝 Project Structure

```
ClassAttendance/
├── src/main/java/org/example/classattendance/
│   ├── config/              # Configuration classes
│   │   ├── RabbitMQConfig.java
│   │   └── WebSocketConfig.java
│   ├── controller/          # REST & Web controllers
│   │   ├── ProfessorController.java
│   │   ├── StudentController.java
│   │   └── WebController.java
│   ├── dto/                 # Data Transfer Objects
│   ├── entity/              # JPA Entities
│   ├── repository/          # Spring Data repositories
│   └── service/             # Business logic
├── src/main/resources/
│   ├── application.properties
│   └── templates/           # Thymeleaf templates
├── compose.yaml             # Docker Compose configuration
├── pom.xml                  # Maven configuration
└── README.md                # This file
```

## 🎯 Future Enhancements

- [ ] Add authentication and authorization (Spring Security)
- [ ] Implement professor accounts and login
- [ ] Generate attendance reports (PDF/Excel)
- [ ] Email notifications
- [ ] Mobile app for QR scanning
- [ ] Analytics dashboard
- [ ] Multi-language support

## 📄 License

This project is created for educational purposes.

## 👥 Support

For issues or questions:
1. Check the troubleshooting section
2. Review application logs
3. Check Docker container logs: `docker compose logs`

## 🎓 Demo Credentials

Use these student IDs for testing:
- `STU001` - John Doe
- `STU002` - Jane Smith
- `STU003` - Bob Wilson
- `STU004` - Alice Brown

---

**Built with ❤️ using Spring Boot**

