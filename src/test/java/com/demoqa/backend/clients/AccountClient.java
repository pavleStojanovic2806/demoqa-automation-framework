package com.demoqa.backend.clients;

import com.demoqa.backend.core.ApiSpecifications;
import com.demoqa.backend.models.UserCredentials;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class AccountClient {

    private static final String USER_ENDPOINT = "/Account/v1/User";
    private static final String TOKEN_ENDPOINT = "/Account/v1/GenerateToken";

    public Response createUser(UserCredentials credentials) {
        return given().spec(ApiSpecifications.requestSpec())
                .body(credentials)
                .when()
                .post(USER_ENDPOINT);
    }

    public Response generateToken(UserCredentials credentials) {
        return given().spec(ApiSpecifications.requestSpec())
                .body(credentials)
                .when()
                .post(TOKEN_ENDPOINT);
    }

    public Response getUser(String userId, String token) {
        return given().spec(ApiSpecifications.requestSpec())
                .auth().oauth2(token)
                .pathParam("userId", userId)
                .when()
                .get(USER_ENDPOINT + "/{userId}");
    }

    public Response deleteUser(String userId, String token) {
        return given().spec(ApiSpecifications.requestSpec())
                .auth().oauth2(token)
                .pathParam("userId", userId)
                .when()
                .delete(USER_ENDPOINT + "/{userId}");
    }
}