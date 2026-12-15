package com.demoqa.backend.tests;

import com.demoqa.backend.clients.AccountClient;
import com.demoqa.backend.clients.BookStoreClient;
import com.demoqa.backend.core.ApiSpecifications;
import com.demoqa.backend.data.ApiTestData;
import com.demoqa.backend.models.UserCredentials;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertTrue;

public class BookCollectionFlowTest {

    private final AccountClient accountClient = new AccountClient();
    private final BookStoreClient bookStoreClient = new BookStoreClient();

    private String userId;
    private String token;
    private UserCredentials credentials;
    private static final Logger LOGGER = LoggerFactory.getLogger(BookCollectionFlowTest.class);

    @Test
    public void shouldCompleteBookCollectionFlow() {

        // 1. Create user
        credentials = ApiTestData.validUser();

        Response createResponse = accountClient.createUser(credentials);

        userId = createResponse.jsonPath().getString("userID");

        createResponse.then()
                .spec(ApiSpecifications.responseSpec(201))
                .body("userID", not(isEmptyOrNullString()))
                .body("username", equalTo(credentials.getUserName()))
                .body("books", empty());

        // 2. Authenticate user
        Response tokenResponse = accountClient.generateToken(credentials);
        token = tokenResponse.jsonPath().getString("token");

        tokenResponse.then()
                .spec(ApiSpecifications.responseSpec(200))
                .body("status", equalTo("Success"))
                .body("token", not(isEmptyOrNullString()));

        // 3. Get available books
        List<String> isbns = bookStoreClient.getBooks()
                .then()
                .spec(ApiSpecifications.responseSpec(200))
                .body("books.size()", greaterThanOrEqualTo(2))
                .extract()
                .jsonPath()
                .getList("books.isbn", String.class);

        List<String> distinctIsbns = isbns.stream()
                .filter(isbn -> isbn != null && !isbn.isBlank())
                .distinct()
                .toList();

        assertTrue(distinctIsbns.size() >= 2,
                "At least two different books are required.");

        String firstIsbn = distinctIsbns.get(0);
        String secondIsbn = distinctIsbns.get(1);

        // 4. Add first book
        bookStoreClient.addBook(userId, firstIsbn, token)
                .then()
                .spec(ApiSpecifications.responseSpec(201))
                .body("books.isbn", contains(firstIsbn));

        // 5. Verify added book
        verifyCollection(firstIsbn);

        // 6. Replace first book with second book
        bookStoreClient.replaceBook(
                        userId, firstIsbn, secondIsbn, token)
                .then()
                .spec(ApiSpecifications.responseSpec(200))
                .body("books.isbn", contains(secondIsbn));

        verifyCollection(secondIsbn);

        // 7. Remove second book
        bookStoreClient.deleteBook(userId, secondIsbn, token)
                .then()
                .spec(ApiSpecifications.responseSpec(204));

        // 8. Verify empty collection
        accountClient.getUser(userId, token)
                .then()
                .spec(ApiSpecifications.responseSpec(200))
                .body("userId", equalTo(userId))
                .body("books", empty());
    }

    private void verifyCollection(String expectedIsbn) {
        accountClient.getUser(userId, token)
                .then()
                .spec(ApiSpecifications.responseSpec(200))
                .body("userId", equalTo(userId))
                .body("books.isbn", contains(expectedIsbn));
    }

    @AfterMethod(alwaysRun = true)
    public void cleanup() {
        try {
            if (userId == null || userId.isBlank()) {
                return;
            }

            if (token == null || token.isBlank()) {
                LOGGER.warn(
                        "Cannot delete test user {}: token unavailable",
                        userId
                );
                return;
            }

            LOGGER.debug("Deleting test user: {}", userId);

            accountClient.deleteUser(userId, token)
                    .then()
                    .spec(ApiSpecifications.responseSpec(204));

            LOGGER.info("Test user successfully deleted: {}", userId);

        } finally {
            userId = null;
            token = null;
        }
    }
}