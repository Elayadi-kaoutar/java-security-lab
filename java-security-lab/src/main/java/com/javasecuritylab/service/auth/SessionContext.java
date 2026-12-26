package com.javasecuritylab.service.auth;

/** Jeton de l'utilisateur connecté, conservé en mémoire. */
public class SessionContext {
    private volatile String token;

    public void open(String newToken) { token = newToken; }
    public void close() { token = null; }
    public String token() { return token; }
}
