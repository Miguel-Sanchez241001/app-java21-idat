package pe.com.alfinbanco.app.security.hash;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class HashService {

    public String hash(String rawValue) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawValue.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException ex) {
            log.error("No se pudo inicializar el algoritmo SHA-256", ex);
            throw new IllegalStateException("SHA-256 no disponible", ex);
        }
    }

    public boolean matches(String rawValue, String storedHash) {
        if (rawValue == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String calculatedHash = hash(rawValue);
        return calculatedHash.equalsIgnoreCase(storedHash);
    }
}
