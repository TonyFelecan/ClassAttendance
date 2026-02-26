package org.example.classattendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QRCodeRequest {
    private Long courseId;
    private Integer expirationMinutes = 10;

    // Geolocation lock (optional — if null, no geo restriction is applied)
    private Boolean geoLockEnabled;
    private Double latitude;
    private Double longitude;
    private Double allowedRadiusMeters; // defaults to 100 m when geoLockEnabled and null
}
