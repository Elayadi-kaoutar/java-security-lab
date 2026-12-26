package com.javasecuritylab.app;

import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;

/** Configuration : aucun secret n'est écrit dans le code. */
public record AppConfig(Path dataDirectory, char[] keystorePassword) {
    public static AppConfig load() {
        String directory = System.getProperty("lab.data", "data");
        String password = System.getenv("LAB_KEYSTORE_PASSWORD");
        if (password == null || password.length() < 6) {
            byte[] random = new byte[24]; // aléatoire : valable pour ce lancement seulement
            new SecureRandom().nextBytes(random);
            password = Base64.getUrlEncoder().encodeToString(random);
        }
        return new AppConfig(Path.of(directory), password.toCharArray());
    }
}
