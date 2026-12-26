package com.javasecuritylab.security.jwt;

import com.javasecuritylab.model.JwtValidation;
import com.javasecuritylab.model.JwtValidation.Status;
import com.javasecuritylab.model.Role;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** JWT signé en HS256. La clé est fournie à la construction, jamais écrite dans le code. */
public class HmacJwtProvider implements JwtProvider {
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private final SecretKeySpec key;
    private final Clock clock;
    private final JsonCodec json = new JsonCodec();

    public HmacJwtProvider(byte[] secret, Clock clock) {
        if (secret.length < 32) throw new IllegalArgumentException("Clé HS256 trop courte");
        this.key = new SecretKeySpec(secret, "HmacSHA256");
        this.clock = clock;
    }

    @Override
    public String create(String username, Role role, Duration lifetime) {
        long now = clock.instant().getEpochSecond();
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", username);
        payload.put("role", role.name());
        payload.put("iat", now);
        payload.put("exp", now + lifetime.toSeconds());
        String content = encode(json.write(header)) + "." + encode(json.write(payload));
        return content + "." + sign(content);
    }

    @Override
    public JwtValidation validate(String token) {
        String[] parts = token == null ? new String[0] : token.trim().split("\\.", -1);
        if (parts.length != 3) return malformed();
        try {
            String header = decode(parts[0]);
            String payload = decode(parts[1]);
            // L'algorithme attendu est imposé par le serveur (refus de "none").
            if (!"HS256".equals(json.read(header).get("alg"))) return malformed();
            boolean authentic = MessageDigest.isEqual(
                    sign(parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII),
                    parts[2].getBytes(StandardCharsets.US_ASCII));
            Map<String, String> claims = json.read(payload);
            Status status = Status.INVALID_SIGNATURE;
            if (authentic) {
                long expiry = Long.parseLong(claims.get("exp"));
                status = clock.instant().getEpochSecond() >= expiry ? Status.EXPIRED : Status.VALID;
            }
            return new JwtValidation(status, header, payload, parts[2], claims.get("sub"), claims.get("role"));
        } catch (IllegalArgumentException e) {
            return malformed();
        }
    }

    private JwtValidation malformed() {
        return new JwtValidation(Status.MALFORMED, "", "", "", null, null);
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(key);
            return ENCODER.encodeToString(mac.doFinal(content.getBytes(StandardCharsets.US_ASCII)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String encode(String text) {
        return ENCODER.encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String part) {
        return new String(Base64.getUrlDecoder().decode(part), StandardCharsets.UTF_8);
    }
}
