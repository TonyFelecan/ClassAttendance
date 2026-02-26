package org.example.classattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CheckInRequest {
    private String sessionCode;
    private String studentId;
    private String deviceInfo;

    // Student's GPS coordinates (sent by the browser before submitting)
    private Double latitude;
    private Double longitude;
}
