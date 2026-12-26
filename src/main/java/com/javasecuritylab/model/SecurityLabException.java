package com.javasecuritylab.model;

/** Erreur métier dont le message peut être affiché sans divulguer de détail interne. */
public class SecurityLabException extends RuntimeException {
    public SecurityLabException(String message) { super(message); }
    public SecurityLabException(String message, Throwable cause) { super(message, cause); }
}
