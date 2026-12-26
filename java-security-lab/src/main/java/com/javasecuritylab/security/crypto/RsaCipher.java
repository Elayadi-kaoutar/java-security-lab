package com.javasecuritylab.security.crypto;

import com.javasecuritylab.model.SecurityLabException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;

/** RSA 2048 bits avec remplissage OAEP (SHA-256). */
public class RsaCipher {
    /** 256 octets de module - 2 x 32 (empreinte) - 2. */
    public static final int MAX_PLAIN_BYTES = 190;

    public KeyPair generateKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new SecurityLabException("Génération des clés RSA impossible", e);
        }
    }

    public String encrypt(String plainText, PublicKey key) {
        byte[] data = plainText.getBytes(StandardCharsets.UTF_8);
        if (data.length > MAX_PLAIN_BYTES) {
            throw new SecurityLabException("RSA est limité à " + MAX_PLAIN_BYTES + " octets : utilisez AES");
        }
        try {
            return Base64.getEncoder().encodeToString(cipher(Cipher.ENCRYPT_MODE, key).doFinal(data));
        } catch (GeneralSecurityException e) {
            throw new SecurityLabException("Chiffrement RSA impossible", e);
        }
    }

    public String decrypt(String encoded, PrivateKey key) {
        try {
            byte[] data = Base64.getDecoder().decode(encoded.trim());
            return new String(cipher(Cipher.DECRYPT_MODE, key).doFinal(data), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new SecurityLabException("Déchiffrement RSA refusé", e);
        }
    }

    private Cipher cipher(int mode, Key key) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher.init(mode, key, new OAEPParameterSpec("SHA-256", "MGF1",
                MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
        return cipher;
    }
}
