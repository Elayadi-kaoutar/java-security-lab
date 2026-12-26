package com.javasecuritylab.security.password;

import com.javasecuritylab.model.SecurityLabException;
import java.nio.charset.StandardCharsets;
import org.mindrot.jbcrypt.BCrypt;

/** BCrypt : sel aléatoire intégré à l'empreinte et coût réglable. */
public class BcryptPasswordHasher implements PasswordHasher {
    private static final int MAX_BYTES = 72; // BCrypt ignore les octets suivants
    private final int cost;

    public BcryptPasswordHasher(int cost) { this.cost = cost; }

    @Override
    public String hash(char[] password) {
        String value = new String(password);
        if (value.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new SecurityLabException("Mot de passe trop long (72 octets maximum)");
        }
        return BCrypt.hashpw(value, BCrypt.gensalt(cost));
    }

    @Override
    public boolean verify(char[] password, String storedHash) {
        String value = new String(password);
        return value.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES
                && BCrypt.checkpw(value, storedHash);
    }
}
