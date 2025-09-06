package utils;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import config.ConfigManager;

public class RestAssuredManager {

    private static RequestSpecification requestSpec;

    public static RequestSpecification getRequestSpecification() {
        if (requestSpec == null) {
            String baseURI = ConfigManager.get("baseURI");

            requestSpec = new RequestSpecBuilder()
                    .setBaseUri(baseURI)
                    .setContentType(ContentType.JSON)
                    .addFilter(new RequestLoggingFilter())
                    .addFilter(new ResponseLoggingFilter())
                    .build();

            RestAssured.requestSpecification = requestSpec;
        }
        return requestSpec;
    }
}
