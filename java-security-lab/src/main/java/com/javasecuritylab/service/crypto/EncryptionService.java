package com.javasecuritylab.service.crypto;

import com.javasecuritylab.model.SecurityLabException;
import com.javasecuritylab.security.crypto.AesGcmCipher;
import com.javasecuritylab.security.crypto.RsaCipher;
import java.security.KeyPair;
import java.util.Base64;
import javax.crypto.SecretKey;

/** Conserve les clés en mémoire uniquement, le temps de la session. */
public class EncryptionService {
    private final AesGcmCipher aes = new AesGcmCipher();
    private final RsaCipher rsa = new RsaCipher();
    private volatile SecretKey aesKey;
    private volatile KeyPair rsaKeys;

    public String generateAesKey() {
        aesKey = aes.generateKey();
        return base64(aesKey.getEncoded());
    }

    public String encryptAes(String text) { return aes.encrypt(text, requireAes()); }

    public String decryptAes(String encrypted) { return aes.decrypt(encrypted, requireAes()); }

    /** @return {clé publique, clé privée} en Base64, à des fins pédagogiques. */
    public String[] generateRsaKeys() {
        rsaKeys = rsa.generateKeyPair();
        return new String[]{base64(rsaKeys.getPublic().getEncoded()), base64(rsaKeys.getPrivate().getEncoded())};
    }

    public String encryptRsa(String text) { return rsa.encrypt(text, requireRsa().getPublic()); }

    public String decryptRsa(String encrypted) { return rsa.decrypt(encrypted, requireRsa().getPrivate()); }

    private SecretKey requireAes() {
        if (aesKey == null) throw new SecurityLabException("Générez d'abord une clé AES");
        return aesKey;
    }

    private KeyPair requireRsa() {
        if (rsaKeys == null) throw new SecurityLabException("Générez d'abord les clés RSA");
        return rsaKeys;
    }

    private static String base64(byte[] bytes) { return Base64.getEncoder().encodeToString(bytes); }
}
