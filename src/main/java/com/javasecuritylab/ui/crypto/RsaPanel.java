package com.javasecuritylab.ui.crypto;

import com.javasecuritylab.controller.crypto.RsaController;
import com.javasecuritylab.ui.component.LabPanel;
import com.javasecuritylab.ui.component.StyledButton;
import com.javasecuritylab.ui.theme.DarkTheme;
import javax.swing.JTextArea;

public class RsaPanel extends LabPanel implements RsaController.View {
    private final StyledButton generate = new StyledButton("Générer les clés", DarkTheme.PURPLE);
    private final StyledButton encrypt = new StyledButton("Chiffrer (clé publique)", DarkTheme.GREEN);
    private final StyledButton decrypt = new StyledButton("Déchiffrer (clé privée)", DarkTheme.PURPLE);
    private final JTextArea publicKey, privateKey, plain, cipher, decrypted;

    public RsaPanel() {
        super("RSA 2048 (asymétrique)", "La clé publique chiffre, seule la clé privée déchiffre (OAEP SHA-256).");
        buttons(generate, encrypt, decrypt);
        plain = area("Texte clair (190 octets maximum)", 2, true);
        cipher = area("Texte chiffré", 4, true);
        decrypted = area("Texte déchiffré", 2, false);
        publicKey = area("Clé publique", 4, false);
        privateKey = area("Clé privée (ne jamais l'exposer en production)", 4, false);
    }

    @Override public String plainText() { return plain.getText(); }
    @Override public String cipherText() { return cipher.getText(); }
    @Override public void showKeys(String pub, String priv) { publicKey.setText(pub); privateKey.setText(priv); }
    @Override public void showCipherText(String text) { cipher.setText(text); decrypted.setText(""); }
    @Override public void showDecrypted(String text) { decrypted.setText(text); }
    @Override public void onGenerate(Runnable a) { generate.on(a); }
    @Override public void onEncrypt(Runnable a) { encrypt.on(a); }
    @Override public void onDecrypt(Runnable a) { decrypt.on(a); }
}
