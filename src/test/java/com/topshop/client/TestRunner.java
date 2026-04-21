package com.topshop.client;

import com.topshop.configs.Config;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.ErrorLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class TestRunner extends RestClient {

    protected static RequestSpecification initSpec(ContentType contentType) {
        return new RequestSpecBuilder()
                .setContentType(contentType)
                .setBaseUri(Config.getBaseUrl())
                .addFilter(new ErrorLoggingFilter())
                .build();
    }
}
