package com.marksandspencer.dataextract;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "management.health.probes.enabled=true"})
public class ProductHierarchyHealthAcceptanceTest {

    @LocalServerPort
    protected int port;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    private String healthApi = "/actuator/producthierarchy/dex/health";

    private String healthReadinessApi = "/actuator/producthierarchy/dex/health/readiness";

    private static final String CONTRACT_RAML_HEALTH_RESPONSE_JSON = "contract/raml/responses/get-health-response.schema.json";

    private final String baseUrl = "http://localhost:";

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
    }

    @Test
    @DisplayName("Testing Health API")
    public void shouldGetHealthEndpoint() {

        given().when().get(getPath(healthApi))
                .then()
                .statusCode(HttpStatus.SC_OK);
    }

    @Test
    @DisplayName("Testing Health Readiness API")
    public void shouldGetHealthReadinessEndpoint() {

        given().when().get(getPath(healthReadinessApi))
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_HEALTH_RESPONSE_JSON));
    }

    private String getPath(String path) {
        return baseUrl + port + path;
    }
}
