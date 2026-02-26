package org.example.classattendance.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class QRCodeResponse {
    private Long sessionId;
    private String sessionCode;
    private String qrCodeBase64;
    private String qrText;
    private String expirationTime;
    private int expirationMinutes;
    // extra fields for the modal (populated when fetching an existing session)
    private String courseCode;
    private String courseName;
    private String startTime;

    // original constructor used by generateQRCode (keeps backward compat)
    public QRCodeResponse(Long sessionId, String sessionCode, String qrCodeBase64,
                          String qrText, String expirationTime, int expirationMinutes) {
        this.sessionId = sessionId;
        this.sessionCode = sessionCode;
        this.qrCodeBase64 = qrCodeBase64;
        this.qrText = qrText;
        this.expirationTime = expirationTime;
        this.expirationMinutes = expirationMinutes;
    }
}
