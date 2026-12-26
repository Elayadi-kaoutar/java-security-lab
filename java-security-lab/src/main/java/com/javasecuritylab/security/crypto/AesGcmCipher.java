package com.javasecuritylab.security.crypto;

import com.javasecuritylab.model.SecurityLabException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** AES-256-GCM. Format produit : Base64(IV de 12 octets + texte chiffré + tag). */
public class AesGcmCipher {
    private static final int IV_LENGTH = 12;
    private static final int TAG_BITS = 128;
    private final SecureRandom random = new SecureRandom();

    public SecretKey generateKey() {
        try {
            KeyGenerator generator = KeyGenerator.getInstance("AES");
            generator.init(256);
            return generator.generateKey();
        } catch (GeneralSecurityException e) {
            throw new SecurityLabException("Génération de la clé AES impossible", e);
        }
    }

    public String encrypt(String plainText, SecretKey key) {
        byte[] iv = new byte[IV_LENGTH];
        random.nextBytes(iv); // un IV neuf à chaque message
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            byte[] all = ByteBuffer.allocate(IV_LENGTH + encrypted.length).put(iv).put(encrypted).array();
            return Base64.getEncoder().encodeToString(all);
        } catch (GeneralSecurityException e) {
            throw new SecurityLabException("Chiffrement AES impossible", e);
        }
    }

    public String decrypt(String encoded, SecretKey key) {
        try {
            byte[] all = Base64.getDecoder().decode(encoded.trim());
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, all, 0, IV_LENGTH));
            byte[] plain = cipher.doFinal(all, IV_LENGTH, all.length - IV_LENGTH);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new SecurityLabException("Déchiffrement refusé : données altérées ou mauvaise clé", e);
        }
    }
}
