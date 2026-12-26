package com.javasecuritylab.security.tls;

import com.javasecuritylab.model.SecurityLabException;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Exécute l'outil keytool du JDK. Le mot de passe passe par l'environnement, pas par la ligne de commande. */
public class KeytoolRunner {
    private static final String ENV_NAME = "LAB_STORE_PASS";
    private final char[] password;

    public KeytoolRunner(char[] password) { this.password = password.clone(); }

    public void run(String... arguments) {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "keytool").toString());
        command.addAll(List.of(arguments));
        command.addAll(List.of("-storetype", "PKCS12", "-storepass:env", ENV_NAME));
        ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true);
        builder.environment().put(ENV_NAME, new String(password));
        try {
            Process process = builder.start();
            String output = new String(process.getInputStream().readAllBytes(), Charset.defaultCharset());
            if (process.waitFor() != 0) {
                throw new SecurityLabException("keytool a échoué : " + output.strip());
            }
        } catch (IOException e) {
            throw new SecurityLabException("Impossible de lancer keytool", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SecurityLabException("keytool interrompu", e);
        }
    }
}
