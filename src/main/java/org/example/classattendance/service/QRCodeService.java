package org.example.classattendance.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

@Service
public class QRCodeService {

    public String generateQRCodeBase64(String data, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

        byte[] qrCodeBytes = outputStream.toByteArray();
        return Base64.getEncoder().encodeToString(qrCodeBytes);
    }

    /**
     * Build a URL payload that phones can open directly.
     * Example: https://your-host/student?session=abc
     */
    public String generateSessionUrl(String baseUrl, String sessionCode) {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "http://localhost:8080/";
        }
        // Avoid double slashes
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + "/student?session=" + sessionCode;
    }

    public String generateSessionQRData(String sessionCode, Long courseId, String timestamp) {
        // Keep original text format (copy/paste fallback)
        StringBuilder qrData = new StringBuilder();
        qrData.append("SESSION:").append(sessionCode);
        qrData.append("|COURSE:").append(courseId);
        qrData.append("|TIME:").append(timestamp);


        return qrData.toString();
    }
}
