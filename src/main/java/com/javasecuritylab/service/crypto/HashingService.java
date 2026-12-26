package com.javasecuritylab.service.crypto;

import com.javasecuritylab.security.crypto.Sha256Hasher;
import java.nio.charset.StandardCharsets;

public class HashingService {
    public record Avalanche(String modifiedText, String originalHash, String modifiedHash, int differentBits) { }

    private final Sha256Hasher hasher = new Sha256Hasher();

    public String hash(String text) { return hasher.hex(text); }

    public boolean sameHash(String first, String second) {
        return first.trim().equalsIgnoreCase(second.trim());
    }

    /** Modifie le dernier caractère et compte les bits de l'empreinte qui changent. */
    public Avalanche avalanche(String text) {
        String modified = text.isEmpty() ? "a"
                : text.substring(0, text.length() - 1) + (text.endsWith("a") ? 'b' : 'a');
        byte[] a = hasher.digest(text.getBytes(StandardCharsets.UTF_8));
        byte[] b = hasher.digest(modified.getBytes(StandardCharsets.UTF_8));
        int bits = 0;
        for (int i = 0; i < a.length; i++) bits += Integer.bitCount((a[i] ^ b[i]) & 0xff);
        return new Avalanche(modified, hasher.hex(text), hasher.hex(modified), bits);
    }
}
