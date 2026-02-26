package org.example.classattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceHistoryEntry {
    private Long id;
    private String courseCode;
    private String courseName;
    private String professorName;
    private Long sessionId;
    private String date;       // e.g. "25 Feb 2026"
    private String checkInTime; // e.g. "14:35:22"
}

