package com.javasecuritylab.controller.crypto;

import com.javasecuritylab.controller.BackgroundTask;
import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.service.crypto.EncryptionService;

public class RsaController {
    public interface View extends StatusView {
        String plainText();
        String cipherText();
        void showKeys(String publicKey, String privateKey);
        void showCipherText(String text);
        void showDecrypted(String text);
        void onGenerate(Runnable action);
        void onEncrypt(Runnable action);
        void onDecrypt(Runnable action);
    }

    public RsaController(View view, EncryptionService service) {
        view.onGenerate(() -> BackgroundTask.run(view, service::generateRsaKeys, keys -> {
            view.showKeys(keys[0], keys[1]);
            view.showStatus(true, "Paire RSA 2048 bits générée (clé privée affichée pour la démo uniquement)");
        }));
        view.onEncrypt(() -> {
            String text = view.plainText();
            BackgroundTask.run(view, () -> service.encryptRsa(text), result -> {
                view.showCipherText(result);
                view.showStatus(true, "Chiffré avec la clé publique");
            });
        });
        view.onDecrypt(() -> {
            String text = view.cipherText();
            BackgroundTask.run(view, () -> service.decryptRsa(text), result -> {
                view.showDecrypted(result);
                view.showStatus(true, "Déchiffré avec la clé privée");
            });
        });
    }
}
