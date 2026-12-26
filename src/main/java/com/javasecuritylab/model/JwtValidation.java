package com.javasecuritylab.model;

public record JwtValidation(Status status, String header, String payload, String signature,
                            String subject, String role) {
    public enum Status { VALID, EXPIRED, INVALID_SIGNATURE, MALFORMED }

    public boolean isValid() { return status == Status.VALID; }
}
