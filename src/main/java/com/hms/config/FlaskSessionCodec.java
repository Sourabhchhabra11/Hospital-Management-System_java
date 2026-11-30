package com.hms.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.util.zip.*;

/** Flask SecureCookieSessionInterface / itsdangerous URLSafeTimedSerializer compatibility. */
@Component
public class FlaskSessionCodec {
    private final ObjectMapper json = new ObjectMapper();
    private final byte[] key;
    private final java.time.Clock clock;
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();
    @org.springframework.beans.factory.annotation.Autowired
    public FlaskSessionCodec(@Value("${hms.session-secret}") String secret) {
        this(secret, java.time.Clock.systemUTC());
    }
    public FlaskSessionCodec(String secret, java.time.Clock clock) {
        this.clock = clock;
        key = hmac(secret.getBytes(StandardCharsets.UTF_8), "cookie-session".getBytes(StandardCharsets.UTF_8));
    }
    public Map<String, Object> decode(String cookie) {
        if (cookie == null || cookie.length() > 16384) return new LinkedHashMap<>();
        try {
            int signatureAt = cookie.lastIndexOf('.');
            String signed = cookie.substring(0, signatureAt);
            if (!MessageDigest.isEqual(hmac(key, signed.getBytes(StandardCharsets.US_ASCII)), DECODER.decode(cookie.substring(signatureAt + 1))))
                return new LinkedHashMap<>();
            int timestampAt = signed.lastIndexOf('.');
            byte[] stamp = DECODER.decode(signed.substring(timestampAt + 1));
            if (stamp.length > 8) return new LinkedHashMap<>();
            long timestamp = 0;
            for (byte b : stamp) timestamp = (timestamp << 8) | (b & 255L);
            long age = clock.instant().getEpochSecond() - timestamp;
            if (age < 0 || age > 31L * 24 * 3600) return new LinkedHashMap<>();
            String payload = signed.substring(0, timestampAt);
            boolean compressed = payload.startsWith(".");
            byte[] bytes = DECODER.decode(compressed ? payload.substring(1) : payload);
            if (compressed) {
                try (var stream = new InflaterInputStream(new ByteArrayInputStream(bytes))) {
                    bytes = stream.readNBytes(65537);
                    if (bytes.length > 65536) return new LinkedHashMap<>();
                }
            }
            return new LinkedHashMap<>(json.readValue(bytes, new TypeReference<Map<String, Object>>() {}));
        } catch (Exception invalidCookie) { return new LinkedHashMap<>(); }
    }
    public String encode(Map<String, Object> data) {
        try {
            byte[] bytes = json.writeValueAsBytes(data);
            ByteArrayOutputStream compressed = new ByteArrayOutputStream();
            try (var stream = new DeflaterOutputStream(compressed)) { stream.write(bytes); }
            String payload = compressed.size() < bytes.length - 1
                    ? "." + ENCODER.encodeToString(compressed.toByteArray()) : ENCODER.encodeToString(bytes);
            long now = clock.instant().getEpochSecond();
            ByteArrayOutputStream timestamp = new ByteArrayOutputStream();
            boolean started = false;
            for (int shift = 56; shift >= 0; shift -= 8) {
                int b = (int) ((now >>> shift) & 255);
                if (b != 0 || started) { timestamp.write(b); started = true; }
            }
            String signed = payload + "." + ENCODER.encodeToString(timestamp.toByteArray());
            return signed + "." + ENCODER.encodeToString(hmac(key, signed.getBytes(StandardCharsets.US_ASCII)));
        } catch (IOException e) { throw new IllegalStateException("Cannot serialize session", e); }
    }
    private static byte[] hmac(byte[] key, byte[] bytes) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            return mac.doFinal(bytes);
        } catch (java.security.GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
}
