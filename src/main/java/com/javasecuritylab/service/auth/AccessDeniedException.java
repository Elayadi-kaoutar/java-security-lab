package com.javasecuritylab.service.auth;

import com.javasecuritylab.model.SecurityLabException;

public class AccessDeniedException extends SecurityLabException {
    public AccessDeniedException(String message) { super(message); }
}
