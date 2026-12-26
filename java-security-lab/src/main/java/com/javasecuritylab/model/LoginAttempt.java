package com.javasecuritylab.model;

import java.util.List;

public record LoginAttempt(boolean success, String executedSql, List<String> matchedAccounts) { }
