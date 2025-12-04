package com.team4.patientservice.utils;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Base64;

@Slf4j
@Component
@Converter
public class AttributeEncryptor implements AttributeConverter<String, String> {

    private static final String AES = "AES";

    @Value("${jwt.secret-key}")
    private String SECRET_KEY;

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) return null;
        try {
            Key key = new SecretKeySpec(SECRET_KEY.substring(0, 32).getBytes(), AES);
            Cipher cipher = Cipher.getInstance(AES);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return Base64.getEncoder().encodeToString(cipher.doFinal(attribute.getBytes()));
        } catch (Exception e) {
            throw new IllegalStateException("Error encrypting data", e);
        }
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) return null;

        // Trim whitespace trước khi decode
        String trimmedData = dbData.trim();

        try {
            // Kiểm tra xem dữ liệu có phải là base64 hợp lệ không
            // Nếu không phải base64, có thể là plain text từ database cũ -> trả về nguyên bản
            try {
                Base64.getDecoder().decode(trimmedData);
            } catch (IllegalArgumentException e) {
                // Dữ liệu không phải base64 -> có thể là plain text, trả về nguyên bản
                return trimmedData;
            }

            Key key = new SecretKeySpec(SECRET_KEY.getBytes(), AES);
            Cipher cipher = Cipher.getInstance(AES);
            cipher.init(Cipher.DECRYPT_MODE, key);
            return new String(cipher.doFinal(Base64.getDecoder().decode(trimmedData)));
        } catch (Exception e) {
            // Nếu decrypt thất bại, có thể dữ liệu là plain text -> trả về nguyên bản
            // Log warning nhưng không throw exception để tránh crash
            log.warn("Failed to decrypt data (possibly plain text from old database), returning as-is. Error: {}", e.getMessage());
            return trimmedData;
        }
    }
}