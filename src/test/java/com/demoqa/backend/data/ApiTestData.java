package com.demoqa.backend.data;

import com.demoqa.backend.models.UserCredentials;

import java.util.UUID;

public final class ApiTestData {

    private static final String VALID_PASSWORD = "Test123!";

    private ApiTestData() {
    }

    public static UserCredentials validUser() {
        return new UserCredentials(
                generateUsername(),
                VALID_PASSWORD
        );
    }

    public static UserCredentials userWithInvalidPassword() {
        return new UserCredentials(
                generateUsername(),
                "abc"
        );
    }

    private static String generateUsername() {
        return "qa_" + UUID.randomUUID();
    }
}