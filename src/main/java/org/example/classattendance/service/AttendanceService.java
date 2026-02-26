package org.example.classattendance.service;

import com.google.zxing.WriterException;
import org.example.classattendance.dto.*;
import org.example.classattendance.dto.AttendanceHistoryEntry;
import org.example.classattendance.entity.Attendance;
import org.example.classattendance.entity.AttendanceSession;
import org.example.classattendance.entity.Course;
import org.example.classattendance.entity.Student;
import org.example.classattendance.repository.AttendanceRepository;
import org.example.classattendance.repository.AttendanceSessionRepository;
import org.example.classattendance.repository.CourseRepository;
import org.example.classattendance.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRepository attendanceRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final QRCodeService qrCodeService;
    private final MessagingService messagingService;
    private final SimpMessagingTemplate messagingTemplate;

    @Value("${attendance.qr.default-expiration-minutes:10}")
    private int defaultExpirationMinutes;

    @Value("${attendance.students.auto-create:false}")
    private boolean autoCreateStudents;

    @Value("${attendance.qr.base-url:http://localhost:8080}")
    private String qrBaseUrl;

    public AttendanceService(AttendanceSessionRepository sessionRepository,
                             AttendanceRepository attendanceRepository,
                             CourseRepository courseRepository,
                             StudentRepository studentRepository,
                             QRCodeService qrCodeService,
                             MessagingService messagingService,
                             SimpMessagingTemplate messagingTemplate) {
        this.sessionRepository = sessionRepository;
        this.attendanceRepository = attendanceRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.qrCodeService = qrCodeService;
        this.messagingService = messagingService;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public QRCodeResponse generateQRCode(QRCodeRequest request) throws WriterException, IOException {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));

        String sessionCode = UUID.randomUUID().toString();
        LocalDateTime startTime = LocalDateTime.now();
        int expirationMinutes = request.getExpirationMinutes() != null ?
                request.getExpirationMinutes() : defaultExpirationMinutes;
        LocalDateTime expirationTime = startTime.plusMinutes(expirationMinutes);

        AttendanceSession session = new AttendanceSession();
        session.setCourse(course);
        session.setSessionCode(sessionCode);
        session.setStartTime(startTime);
        session.setExpirationTime(expirationTime);
        session.setActive(true);

        // Geolocation lock — only applied when the professor explicitly enables it
        if (Boolean.TRUE.equals(request.getGeoLockEnabled())
                && request.getLatitude() != null && request.getLongitude() != null) {
            session.setLatitude(request.getLatitude());
            session.setLongitude(request.getLongitude());
            session.setAllowedRadiusMeters(
                    request.getAllowedRadiusMeters() != null ? request.getAllowedRadiusMeters() : 100.0
            );
        }

        session = sessionRepository.save(session);

        String qrText = qrCodeService.generateSessionQRData(
                sessionCode,
                course.getId(),
                startTime.toString()
        );

        // Phone-friendly QR payload: a URL that opens the student page
        String qrUrl = qrCodeService.generateSessionUrl(qrBaseUrl, sessionCode);

        String qrCodeBase64 = qrCodeService.generateQRCodeBase64(qrUrl, 300, 300);

        return new QRCodeResponse(
                session.getId(),
                sessionCode,
                qrCodeBase64,
                qrText,
                expirationTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                expirationMinutes
        );
    }

    @Transactional
    public CheckInResponse checkIn(CheckInRequest request) {
        AttendanceSession session = sessionRepository.findBySessionCode(request.getSessionCode())
                .orElseThrow(() -> new RuntimeException("Invalid QR code"));

        if (session.isExpired()) {
            return new CheckInResponse(false, "QR code has expired", null, null);
        }

        // Geolocation check — runs before anything else so location errors are caught early
        try {
            validateGeolocation(session, request.getLatitude(), request.getLongitude());
        } catch (RuntimeException geoEx) {
            return new CheckInResponse(false, geoEx.getMessage(), null, null);
        }

        String rawStudentId = request.getStudentId();
        if (rawStudentId == null || rawStudentId.trim().isEmpty()) {
            return new CheckInResponse(false, "Student ID is required", null, null);
        }
        String rawTrimmed = rawStudentId.trim();
        boolean isEmail = rawTrimmed.contains("@");

        Student student;
        if (isEmail) {
            // Input is an institutional email – look up by email field first
            String email = rawTrimmed.toLowerCase();
            student = studentRepository.findByEmail(email)
                    .orElseGet(() -> {
                        if (!autoCreateStudents) {
                            throw new RuntimeException("Student not found. Please contact your administrator.");
                        }
                        // Derive a clean studentId from the email local-part
                        String localPart = email.substring(0, email.indexOf('@'));
                        String derivedStudentId = localPart.toUpperCase();
                        Student s = new Student();
                        // Use the derived ID, but avoid collisions by appending a suffix if needed
                        s.setStudentId(studentRepository.findByStudentId(derivedStudentId).isPresent()
                                ? derivedStudentId + "_" + System.currentTimeMillis() : derivedStudentId);
                        // Split "lastname.firstname" → set names from email convention
                        String[] parts = localPart.split("\\.");
                        s.setFirstName(parts.length > 1 ? capitalize(parts[1]) : capitalize(localPart));
                        s.setLastName(parts.length > 0 ? capitalize(parts[0]) : "Student");
                        s.setEmail(email);
                        try {
                            return studentRepository.save(s);
                        } catch (DataIntegrityViolationException ex) {
                            return studentRepository.findByEmail(email)
                                    .orElseThrow(() -> new RuntimeException("Student not found"));
                        }
                    });
        } else {
            // Legacy numeric/code student ID path
            String studentId = rawTrimmed.toUpperCase();
            student = studentRepository.findByStudentId(studentId)
                    .orElseGet(() -> {
                        if (!autoCreateStudents) {
                            throw new RuntimeException("Student not found. Use STU001-STU004 (demo) or ask admin to create you.");
                        }
                        Student s = new Student();
                        s.setStudentId(studentId);
                        s.setFirstName("Student");
                        s.setLastName(studentId);
                        s.setEmail(studentId.toLowerCase() + "@example.local");
                        try {
                            return studentRepository.save(s);
                        } catch (DataIntegrityViolationException ex) {
                            return studentRepository.findByStudentId(studentId)
                                    .orElseThrow(() -> new RuntimeException("Student not found"));
                        }
                    });
        }

        // Check for duplicate attendance
        if (attendanceRepository.existsBySessionIdAndStudentId(session.getId(), student.getId())) {
            return new CheckInResponse(false, "You have already checked in", null, null);
        }

        Attendance attendance = new Attendance();
        attendance.setSession(session);
        attendance.setStudent(student);
        attendance.setCheckInTime(LocalDateTime.now());
        attendance.setDeviceInfo(request.getDeviceInfo());

        attendanceRepository.save(attendance);

        // Update attendance count
        int currentCount = attendanceRepository.findBySessionId(session.getId()).size();

        // Publish update via RabbitMQ
        AttendanceUpdateMessage message = new AttendanceUpdateMessage(
                session.getId(),
                currentCount,
                student.getFirstName() + " " + student.getLastName(),
                attendance.getCheckInTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        );
        messagingService.publishAttendanceUpdate(message);

        // Send real-time update via WebSocket
        messagingTemplate.convertAndSend("/topic/attendance/" + session.getId(), message);

        return new CheckInResponse(
                true,
                "Attendance marked successfully",
                attendance.getCheckInTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                session.getCourse().getCourseName()
        );
    }

    public List<Attendance> getStudentAttendanceHistoryByEmail(String email) {
        Student student = studentRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return attendanceRepository.findByStudentIdOrderByCheckInTimeDesc(student.getId());
    }

    public List<AttendanceHistoryEntry> getAttendanceHistoryDtoByEmail(String email) {
        Student student = studentRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Student not found"));
        List<Attendance> records = attendanceRepository.findByStudentIdOrderByCheckInTimeDesc(student.getId());
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        return records.stream().map(a -> new AttendanceHistoryEntry(
                a.getId(),
                a.getSession().getCourse().getCourseCode(),
                a.getSession().getCourse().getCourseName(),
                a.getSession().getCourse().getProfessorName(),
                a.getSession().getId(),
                a.getCheckInTime().format(dateFmt),
                a.getCheckInTime().format(timeFmt)
        )).collect(Collectors.toList());
    }

    public AttendanceSession getSessionById(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
    }

    public List<AttendanceSession> getAllActiveSessions() {
        return sessionRepository.findByActiveTrue();
    }

    public List<Attendance> getSessionAttendances(Long sessionId) {
        return attendanceRepository.findBySessionId(sessionId);
    }

    public QRCodeResponse getQRCodeForSession(Long sessionId) throws WriterException, IOException {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        String qrUrl = qrCodeService.generateSessionUrl(qrBaseUrl, session.getSessionCode());
        String qrCodeBase64 = qrCodeService.generateQRCodeBase64(qrUrl, 300, 300);

        String qrText = qrCodeService.generateSessionQRData(
                session.getSessionCode(),
                session.getCourse().getId(),
                session.getStartTime().toString()
        );

        QRCodeResponse resp = new QRCodeResponse(
                session.getId(),
                session.getSessionCode(),
                qrCodeBase64,
                qrText,
                session.getExpirationTime().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                0
        );
        resp.setCourseCode(session.getCourse().getCourseCode());
        resp.setCourseName(session.getCourse().getCourseName());
        resp.setStartTime(session.getStartTime().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return resp;
    }

    @Transactional
    public void deactivateSession(Long sessionId) {
        AttendanceSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        session.setActive(false);
        sessionRepository.save(session);
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }

    /**
     * Validates that the student's GPS position is within the session's allowed radius.
     * Does nothing when the session has no geolocation lock configured.
     */
    private void validateGeolocation(AttendanceSession session, Double studentLat, Double studentLon) {
        if (session.getLatitude() == null || session.getLongitude() == null) {
            return; // no geo lock on this session
        }
        if (studentLat == null || studentLon == null) {
            throw new RuntimeException(
                "📍 Location required: this session has a geolocation lock. " +
                "Please allow location access in your browser and try again."
            );
        }
        double distance = haversineMetres(
                session.getLatitude(), session.getLongitude(),
                studentLat, studentLon
        );
        double allowed = session.getAllowedRadiusMeters() != null ? session.getAllowedRadiusMeters() : 100.0;
        if (distance > allowed) {
            throw new RuntimeException(String.format(
                "📍 Too far from classroom: you are %.0f m away (max allowed: %.0f m). " +
                "You must be inside the building to check in.", distance, allowed
            ));
        }
    }

    /**
     * Haversine formula — returns the great-circle distance in metres between two GPS points.
     */
    private double haversineMetres(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6_371_000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}

