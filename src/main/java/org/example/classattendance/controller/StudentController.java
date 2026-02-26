package org.example.classattendance.controller;

import org.example.classattendance.dto.AttendanceHistoryEntry;
import org.example.classattendance.dto.CheckInRequest;
import org.example.classattendance.dto.CheckInResponse;
import org.example.classattendance.service.AttendanceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final AttendanceService attendanceService;

    public StudentController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/attendance/checkin")
    public ResponseEntity<CheckInResponse> checkIn(@RequestBody CheckInRequest request) {
        try {
            CheckInResponse response = attendanceService.checkIn(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            CheckInResponse errorResponse = new CheckInResponse(
                    false, e.getMessage(), null, null
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/attendance/history/{studentEmail}")
    public ResponseEntity<List<AttendanceHistoryEntry>> getAttendanceHistory(@PathVariable String studentEmail) {
        List<AttendanceHistoryEntry> history = attendanceService.getAttendanceHistoryDtoByEmail(studentEmail);
        return ResponseEntity.ok(history);
    }
}

