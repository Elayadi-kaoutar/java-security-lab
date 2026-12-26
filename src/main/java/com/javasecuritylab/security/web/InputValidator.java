package com.javasecuritylab.security.web;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Détection pédagogique. La vraie protection XSS reste l'encodage de sortie. */
public class InputValidator {
    public static final int MAX_LENGTH = 500;
    private static final Pattern TAG = Pattern.compile("<\\s*/?\\s*[a-zA-Z!]");
    private static final Pattern HANDLER = Pattern.compile("\\bon[a-z]+\\s*=", Pattern.CASE_INSENSITIVE);
    private static final Pattern SCHEME = Pattern.compile("javascript\\s*:", Pattern.CASE_INSENSITIVE);

    public List<String> findRisks(String input) {
        List<String> risks = new ArrayList<>();
        if (input.length() > MAX_LENGTH) risks.add("Longueur supérieure à " + MAX_LENGTH);
        if (TAG.matcher(input).find()) risks.add("Balise HTML");
        if (HANDLER.matcher(input).find()) risks.add("Gestionnaire d'événement (on...=)");
        if (SCHEME.matcher(input).find()) risks.add("URL javascript:");
        return risks;
    }
}
