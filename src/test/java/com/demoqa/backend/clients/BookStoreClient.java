package com.demoqa.backend.clients;

import com.demoqa.backend.core.ApiSpecifications;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookStoreClient {

    private static final String BOOKS_ENDPOINT = "/BookStore/v1/Books";
    private static final String BOOK_ENDPOINT = "/BookStore/v1/Book";

    public Response getBooks() {
        return given()
                .spec(ApiSpecifications.requestSpec())
                .when()
                .get(BOOKS_ENDPOINT);
    }

    public Response addBook(String userId, String isbn, String token) {

        Map<String, Object> requestBody = Map.of(
                "userId", userId,
                "collectionOfIsbns", List.of(
                        Map.of("isbn", isbn)
                )
        );

        return given()
                .spec(ApiSpecifications.requestSpec())
                .auth().oauth2(token)
                .body(requestBody)
                .when()
                .post(BOOKS_ENDPOINT);
    }

    public Response replaceBook(String userId, String oldIsbn, String newIsbn, String token) {

        Map<String, String> requestBody = Map.of(
                "userId", userId,
                "isbn", newIsbn
        );

        return given()
                .spec(ApiSpecifications.requestSpec())
                .auth().oauth2(token)
                .pathParam("isbn", oldIsbn)
                .body(requestBody)
                .when()
                .put(BOOKS_ENDPOINT + "/{isbn}");
    }

    public Response deleteBook(String userId, String isbn,
                               String token) {

        Map<String, String> requestBody = Map.of(
                "userId", userId,
                "isbn", isbn
        );

        return given()
                .spec(ApiSpecifications.requestSpec())
                .auth().oauth2(token)
                .body(requestBody)
                .when()
                .delete(BOOK_ENDPOINT);
    }
}