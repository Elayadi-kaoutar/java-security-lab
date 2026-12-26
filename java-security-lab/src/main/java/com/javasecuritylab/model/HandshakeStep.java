package com.javasecuritylab.model;

/** observed = true : constaté par le programme ; false : rappel théorique du protocole. */
public record HandshakeStep(String name, String detail, boolean observed) { }
