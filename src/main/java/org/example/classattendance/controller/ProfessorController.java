package org.example.classattendance.controller;

import com.google.zxing.WriterException;
import org.example.classattendance.dto.QRCodeRequest;
import org.example.classattendance.dto.QRCodeResponse;
import org.example.classattendance.entity.Attendance;
import org.example.classattendance.entity.AttendanceSession;
import org.example.classattendance.service.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

    private final AttendanceService attendanceService;

    public ProfessorController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/sessions/generate")
    public ResponseEntity<QRCodeResponse> generateQRCode(@RequestBody QRCodeRequest request) {
        try {
            QRCodeResponse response = attendanceService.generateQRCode(request);
            return ResponseEntity.ok(response);
        } catch (WriterException | IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/sessions")
    public ResponseEntity<List<AttendanceSession>> getAllActiveSessions() {
        List<AttendanceSession> sessions = attendanceService.getAllActiveSessions();
        return ResponseEntity.ok(sessions);
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<AttendanceSession> getSession(@PathVariable Long sessionId) {
        AttendanceSession session = attendanceService.getSessionById(sessionId);
        return ResponseEntity.ok(session);
    }

    @GetMapping("/sessions/{sessionId}/qrcode")
    public ResponseEntity<QRCodeResponse> getSessionQRCode(@PathVariable Long sessionId) {
        try {
            QRCodeResponse response = attendanceService.getQRCodeForSession(sessionId);
            return ResponseEntity.ok(response);
        } catch (WriterException | IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/sessions/{sessionId}/attendances")
    public ResponseEntity<List<Attendance>> getSessionAttendances(@PathVariable Long sessionId) {
        List<Attendance> attendances = attendanceService.getSessionAttendances(sessionId);
        return ResponseEntity.ok(attendances);
    }

    @PostMapping("/sessions/{sessionId}/deactivate")
    public ResponseEntity<Void> deactivateSession(@PathVariable Long sessionId) {
        attendanceService.deactivateSession(sessionId);
        return ResponseEntity.ok().build();
    }
}

