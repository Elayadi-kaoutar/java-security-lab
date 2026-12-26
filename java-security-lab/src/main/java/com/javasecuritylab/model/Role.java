package com.javasecuritylab.model;

import java.util.EnumSet;
import java.util.Set;

/** Rôles applicatifs et permissions associées (principe du moindre privilège). */
public enum Role {
    USER(EnumSet.of(Permission.VIEW_PROFILE)),
    ADMIN(EnumSet.allOf(Permission.class));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) { this.permissions = permissions; }

    public boolean has(Permission permission) { return permissions.contains(permission); }
}
