package org.example.classattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceUpdateMessage {
    private Long sessionId;
    private int attendanceCount;
    private String studentName;
    private String checkInTime;
}

