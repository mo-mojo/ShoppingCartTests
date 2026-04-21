package com.topshop.client;

import com.topshop.configs.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.ErrorLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static com.topshop.configs.Environments.enableApiLogs;

public class TestRunner extends RestClient {

    protected static RequestSpecification initSpec(ContentType contentType) {
        return new RequestSpecBuilder()
                .setContentType(contentType)
                .setBaseUri(Config.getBaseUrl())
                .addFilter(enableApiLogs ? new AllureRestAssured() : new ErrorLoggingFilter())
                .build();
    }
}
