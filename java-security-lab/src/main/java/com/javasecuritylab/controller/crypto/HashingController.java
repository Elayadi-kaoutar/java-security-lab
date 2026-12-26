package com.javasecuritylab.controller.crypto;

import com.javasecuritylab.controller.StatusView;
import com.javasecuritylab.service.crypto.HashingService;

public class HashingController {
    public interface View extends StatusView {
        String firstText();
        String secondText();
        void showReport(String report);
        void onHash(Runnable action);
        void onCompare(Runnable action);
        void onAvalanche(Runnable action);
    }

    public HashingController(View view, HashingService service) {
        view.onHash(() -> {
            view.showReport("SHA-256 : " + service.hash(view.firstText()));
            view.showStatus(true, "Empreinte calculée");
        });
        view.onCompare(() -> {
            String a = service.hash(view.firstText());
            String b = service.hash(view.secondText());
            view.showReport("Texte 1 : " + a + "\nTexte 2 : " + b);
            boolean same = service.sameHash(a, b);
            view.showStatus(same, same ? "Empreintes identiques" : "Empreintes différentes");
        });
        view.onAvalanche(() -> {
            var r = service.avalanche(view.firstText());
            view.showReport("Original : " + r.originalHash() + "\nModifié  : " + r.modifiedHash()
                    + "\nTexte modifié : " + r.modifiedText() + "\nBits différents : " + r.differentBits() + " / 256");
            view.showStatus(true, "Un seul caractère change toute l'empreinte (effet avalanche)");
        });
    }
}
