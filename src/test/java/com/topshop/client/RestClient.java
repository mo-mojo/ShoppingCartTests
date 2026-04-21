package com.topshop.client;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.hamcrest.Matchers;

import static com.topshop.configs.Environments.responseTimeout;
import static io.restassured.RestAssured.given;

public class RestClient {

    protected RestClient() {

    }

    protected static JsonPath postResource(RequestSpecification spec, String requestURL, int statusCode) {
        return given(spec, getResponseSpec(statusCode))
                .post(requestURL)
                .then()
                .extract()
                .response()
                .jsonPath();
    }

    protected static JsonPath postResource(RequestSpecification spec, String requestURL, int statusCode, Object body) {
        return given(spec)
                .body(body)
                .when()
                .post(requestURL)
                .then()
                .spec(getResponseSpec(statusCode))
                .extract()
                .response()
                .jsonPath();
    }

    protected static JsonPath getResource(RequestSpecification spec, String requestURL, int statusCode) {
        return given(spec, getResponseSpec(statusCode))
                .get(requestURL)
                .then()
                .extract()
                .response()
                .jsonPath();
    }

    protected static JsonPath deleteResource(RequestSpecification spec, String requestURL, int statusCode) {
        return given(spec, getResponseSpec(statusCode))
                .delete(requestURL)
                .then()
                .extract()
                .response()
                .jsonPath();
    }

    protected static void deleteResourceNoContent(RequestSpecification spec, String requestURL, int statusCode) {
        given(spec)
                .when()
                .delete(requestURL)
                .then()
                .statusCode(statusCode);
    }

    protected static ResponseSpecification getResponseSpec(int statusCode) {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .expectResponseTime(Matchers.lessThan(responseTimeout))
                .expectStatusCode(statusCode)
                .build();
    }
}
