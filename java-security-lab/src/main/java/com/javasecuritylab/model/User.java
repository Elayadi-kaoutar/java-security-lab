package com.javasecuritylab.model;

public record User(long id, String username, String passwordHash, Role role) { }
