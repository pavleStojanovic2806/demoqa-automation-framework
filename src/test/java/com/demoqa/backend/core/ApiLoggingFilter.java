package com.demoqa.backend.core;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;

public class ApiLoggingFilter implements Filter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    public Response filter(
            FilterableRequestSpecification requestSpec,
            FilterableResponseSpecification responseSpec,
            FilterContext context) {

        String method = requestSpec.getMethod();
        String path = URI.create(requestSpec.getURI()).getPath();

        LOGGER.debug("API Request: {} {}", method, path);

        Response response = context.next(requestSpec, responseSpec);

        LOGGER.debug(
                "API Response: {} {}, status={}, duration={} ms",
                method,
                path,
                response.getStatusCode(),
                response.getTime()
        );

        return response;
    }
}