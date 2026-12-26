package com.javasecuritylab.security;

import static org.junit.jupiter.api.Assertions.*;

import com.javasecuritylab.model.JwtValidation.Status;
import com.javasecuritylab.model.Role;
import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.security.crypto.*;
import com.javasecuritylab.security.csrf.CsrfTokenManager;
import com.javasecuritylab.security.jwt.HmacJwtProvider;
import com.javasecuritylab.security.password.BcryptPasswordHasher;
import com.javasecuritylab.security.web.OutputEncoder;
import java.time.Clock;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class CryptoAndTokenTest {
    @Test
    void aesRoundTripAndTamperDetection() {
        var aes = new AesGcmCipher();
        var key = aes.generateKey();
        String encrypted = aes.encrypt("Sécurité", key);
        assertEquals("Sécurité", aes.decrypt(encrypted, key));
        assertNotEquals(encrypted, aes.encrypt("Sécurité", key));
        String altered = (encrypted.startsWith("A") ? "B" : "A") + encrypted.substring(1);
        assertThrows(SecurityLabException.class, () -> aes.decrypt(altered, key));
    }

    @Test
    void rsaRoundTripAndSizeLimit() {
        var rsa = new RsaCipher();
        var keys = rsa.generateKeyPair();
        assertEquals("secret", rsa.decrypt(rsa.encrypt("secret", keys.getPublic()), keys.getPrivate()));
        assertThrows(SecurityLabException.class, () -> rsa.encrypt("x".repeat(191), keys.getPublic()));
    }

    @Test
    void sha256KnownVector() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                new Sha256Hasher().hex("abc"));
    }

    @Test
    void bcryptNeverStoresThePlainPassword() {
        var hasher = new BcryptPasswordHasher(4);
        String hash = hasher.hash("motdepasse".toCharArray());
        assertFalse(hash.contains("motdepasse"));
        assertTrue(hasher.verify("motdepasse".toCharArray(), hash));
        assertFalse(hasher.verify("autre".toCharArray(), hash));
    }

    @Test
    void jwtValidExpiredForgedAndMalformed() {
        var jwt = new HmacJwtProvider(new byte[32], Clock.systemUTC());
        String token = jwt.create("alice", Role.USER, Duration.ofMinutes(1));
        assertEquals(Status.VALID, jwt.validate(token).status());
        assertEquals(Status.EXPIRED,
                jwt.validate(jwt.create("alice", Role.USER, Duration.ofSeconds(-1))).status());
        var otherKey = new byte[32];
        otherKey[0] = 1;
        assertEquals(Status.INVALID_SIGNATURE,
                new HmacJwtProvider(otherKey, Clock.systemUTC()).validate(token).status());
        assertEquals(Status.MALFORMED, jwt.validate("abc.def").status());
    }

    @Test
    void csrfTokenBoundToSession() {
        var manager = new CsrfTokenManager();
        String token = manager.issue("s1");
        assertTrue(manager.verify("s1", token));
        assertFalse(manager.verify("s2", token));
        assertFalse(manager.verify("s1", "faux"));
    }

    @Test
    void htmlIsEncoded() {
        assertEquals("&lt;a b=&quot;&amp;&#x27;&quot;&gt;", new OutputEncoder().encodeHtml("<a b=\"&'\">"));
    }
}
