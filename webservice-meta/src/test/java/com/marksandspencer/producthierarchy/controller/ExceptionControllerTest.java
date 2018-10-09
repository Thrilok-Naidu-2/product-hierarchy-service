package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class ExceptionControllerTest {

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private UserConfig userConfig;

    @LocalServerPort
    private int port;

    private String path;

    private static final String META_SERVICE_PATH = "/api/meta/gettabdata";

    private static final String AUTHENTICATION_CREDENTIALS = "wrong";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        path = productHierarchyConfig.getEndpoint() + ":" + port + "/api/meta/v1";
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    @Test()
    public void throwsUnauthorisedJson() {
		RestAssured.authentication = basic(AUTHENTICATION_CREDENTIALS, AUTHENTICATION_CREDENTIALS);
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/data/integrity")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test()
    public void testNoResourceFoundJson() {
        RestAssured.authentication = basic(AUTHENTICATION_CREDENTIALS, AUTHENTICATION_CREDENTIALS);
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/wrong")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test()
    public void throwsUnauthorisedUIJson() {
        RestAssured.authentication = basic(AUTHENTICATION_CREDENTIALS, AUTHENTICATION_CREDENTIALS);
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + META_SERVICE_PATH)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }



}
