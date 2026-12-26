package com.javasecuritylab.security.oauth;

import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.security.crypto.Sha256Hasher;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Authorization Server simulé en mémoire : code à usage unique et PKCE (S256). */
public class SimulatedAuthorizationServer {
    private final SecureRandom random = new SecureRandom();
    private final Map<String, String> challengeByCode = new HashMap<>();
    private final Set<String> accessTokens = new HashSet<>();

    public String randomValue() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String challengeOf(String verifier) {
        byte[] digest = new Sha256Hasher().digest(verifier.getBytes(StandardCharsets.US_ASCII));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    }

    public String authorize(String codeChallenge) {
        String code = randomValue();
        challengeByCode.put(code, codeChallenge);
        return code;
    }

    public String exchange(String code, String verifier) {
        String challenge = challengeByCode.remove(code); // usage unique
        if (challenge == null || !challenge.equals(challengeOf(verifier))) {
            throw new SecurityLabException("invalid_grant : code inconnu, déjà utilisé ou PKCE incorrect");
        }
        String token = randomValue();
        accessTokens.add(token);
        return token;
    }

    public boolean isActive(String accessToken) { return accessTokens.contains(accessToken); }
}
