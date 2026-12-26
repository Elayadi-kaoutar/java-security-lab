package com.javasecuritylab.security.web;

/** Encodage pour le contenu et les attributs HTML entre guillemets (pas pour JS, CSS ou URL). */
public class OutputEncoder {
    public String encodeHtml(String input) {
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#x27;");
    }
}
