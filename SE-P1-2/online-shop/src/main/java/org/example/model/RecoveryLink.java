package org.example.model;

import java.util.UUID;

public record RecoveryLink(String token, long userId) {

    public static RecoveryLink issueFor(long userId) {
        return new RecoveryLink(UUID.randomUUID().toString(), userId);
    }
}
