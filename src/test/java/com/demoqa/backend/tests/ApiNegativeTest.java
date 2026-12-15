package com.demoqa.backend.tests;

import com.demoqa.backend.clients.AccountClient;
import com.demoqa.backend.core.ApiSpecifications;
import com.demoqa.backend.data.ApiTestData;
import com.demoqa.backend.models.UserCredentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.*;

public class ApiNegativeTest {

    private final AccountClient accountClient = new AccountClient();
    private String userId;
    private String validToken;
    private static final Logger LOGGER = LoggerFactory.getLogger(ApiNegativeTest.class);

    @Test
    public void shouldRejectUserWithInvalidPassword() {

        UserCredentials credentials = ApiTestData.userWithInvalidPassword();

        accountClient.createUser(credentials)
                .then()
                .spec(ApiSpecifications.responseSpec(400))
                .body("code", equalTo("1300"))
                .body("message", containsString("Passwords"));
    }

    @Test
    public void shouldFailAuthenticationForUnknownUser() {

        UserCredentials credentials = ApiTestData.validUser();

        accountClient.generateToken(credentials)
                .then()
                .spec(ApiSpecifications.responseSpec(200))
                .body("status", equalTo("Failed"))
                .body("token", nullValue())
                .body("result", equalTo("User authorization failed."));
    }

    @Test
    public void shouldRejectRequestWithInvalidToken() {

        UserCredentials credentials =
                ApiTestData.validUser();

        userId = accountClient.createUser(credentials)
                .then()
                .spec(ApiSpecifications.responseSpec(201))
                .body("userID", not(isEmptyOrNullString()))
                .extract()
                .path("userID");

        validToken = accountClient.generateToken(credentials)
                .then()
                .spec(ApiSpecifications.responseSpec(200))
                .body("status", equalTo("Success"))
                .body("token", not(isEmptyOrNullString()))
                .extract()
                .path("token");

        accountClient.getUser(userId, "invalid-token")
                .then()
                .spec(ApiSpecifications.responseSpec(401))
                .body("code", equalTo("1200"))
                .body("message", equalTo("User not authorized!"));
    }

    @AfterMethod(alwaysRun = true)
    public void cleanup() {
        try {
            if (userId == null || userId.isBlank()) {
                return;
            }

            if (validToken == null || validToken.isBlank()) {
                LOGGER.warn(
                        "Cannot delete test user {}: token unavailable",
                        userId
                );
                return;
            }

            LOGGER.debug("Deleting test user: {}", userId);

            accountClient.deleteUser(userId, validToken)
                    .then()
                    .spec(ApiSpecifications.responseSpec(204));

            LOGGER.info("Test user successfully deleted: {}", userId);

        } finally {
            userId = null;
            validToken = null;
        }
    }
}