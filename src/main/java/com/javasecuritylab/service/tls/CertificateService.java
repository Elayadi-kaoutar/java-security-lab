package com.javasecuritylab.service.tls;

import com.javasecuritylab.model.CertificateInfo;
import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.security.crypto.Sha256Hasher;
import com.javasecuritylab.security.tls.KeytoolRunner;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.CertificateEncodingException;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.util.HexFormat;

/** Génère keystore et truststores avec keytool et décrit les certificats X.509. */
public class CertificateService {
    private final Path directory;
    private final KeytoolRunner keytool;

    public CertificateService(Path directory, char[] password) {
        this.directory = directory;
        this.keytool = new KeytoolRunner(password);
    }

    public Path keyStore() { return directory.resolve("server-keystore.p12"); }
    public Path trustStore() { return directory.resolve("client-truststore.p12"); }
    /** Truststore qui ne contient PAS le certificat du serveur. */
    public Path untrustedTrustStore() { return directory.resolve("untrusted-truststore.p12"); }

    public boolean isReady() { return Files.exists(untrustedTrustStore()); }

    public void generate() {
        try {
            Files.createDirectories(directory);
            for (String name : new String[]{"server-keystore.p12", "client-truststore.p12",
                    "untrusted-truststore.p12", "other.p12", "server.cer", "other.cer"}) {
                Files.deleteIfExists(directory.resolve(name));
            }
            createIdentity(keyStore(), "server", "CN=localhost, OU=Java Security Lab, O=Universite, C=MA",
                    directory.resolve("server.cer"), trustStore());
            createIdentity(directory.resolve("other.p12"), "other", "CN=Autorite Inconnue, C=MA",
                    directory.resolve("other.cer"), untrustedTrustStore());
            Files.delete(directory.resolve("other.p12"));
        } catch (IOException e) {
            throw new SecurityLabException("Impossible d'écrire les certificats", e);
        }
    }

    private void createIdentity(Path store, String alias, String dname, Path certificate, Path trust) {
        keytool.run("-genkeypair", "-alias", alias, "-keyalg", "RSA", "-keysize", "2048",
                "-sigalg", "SHA256withRSA", "-validity", "365", "-dname", dname,
                "-ext", "SAN=dns:localhost,ip:127.0.0.1", "-keystore", store.toString());
        keytool.run("-exportcert", "-rfc", "-alias", alias, "-keystore", store.toString(),
                "-file", certificate.toString());
        keytool.run("-importcert", "-noprompt", "-alias", alias, "-file", certificate.toString(),
                "-keystore", trust.toString());
    }

    public CertificateInfo describe(X509Certificate c) {
        String key = c.getPublicKey().getAlgorithm()
                + (c.getPublicKey() instanceof RSAPublicKey rsa ? " " + rsa.getModulus().bitLength() + " bits" : "");
        try {
            String fingerprint = HexFormat.ofDelimiter(":").withUpperCase()
                    .formatHex(new Sha256Hasher().digest(c.getEncoded()));
            return new CertificateInfo(c.getSubjectX500Principal().getName(),
                    c.getIssuerX500Principal().getName(), c.getNotBefore().toInstant().toString(),
                    c.getNotAfter().toInstant().toString(), key, c.getSigAlgName(), fingerprint);
        } catch (CertificateEncodingException e) {
            throw new SecurityLabException("Certificat illisible", e);
        }
    }
}
