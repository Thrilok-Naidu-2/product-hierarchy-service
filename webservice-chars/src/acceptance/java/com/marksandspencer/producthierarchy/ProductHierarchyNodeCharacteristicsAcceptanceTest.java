package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration", "management.health.probes.enabled=true"})
public class ProductHierarchyNodeCharacteristicsAcceptanceTest {

    private static final String PARAM_NODE_ID = "nodeID";

    private static final String GET_NODE_CHARACTERISTICS_SCHEMA_JSON = "contract/raml/responses/get-node-characteristics.schema.json";

    private static final String LISTING_PATH = "/api/producthierarchy/v1/characteristics/listing";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String CONTRACT_RAML_HEALTH_RESPONSE_JSON = "contract/raml/responses/get-health-response.schema.json";

    private String healthAPI = "/actuator/producthierarchychars/health/readiness";

    private static final String baseUrl = "http://localhost";

    @Value("${producthierarchy.uuid.key:x-transaction-id}")
    private String appUuidKey;

    @Autowired
    private ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    @LocalServerPort
    private int port;

    private NodeCharacteristics testNodeCharacteristics;

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setup() {
        buildTestFixture();
    }

    @AfterEach
    public void tearDown() throws Exception {
        deleteTestFixture();
        Thread.sleep(10000);

    }

    @Test
    public void shouldGetCharacteristicsForNode() {
        given()
                .pathParam(PARAM_NODE_ID, "F8-FD")
                .when()
                .get(getNodeCharacteristicsPath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_NODE_CHARACTERISTICS_SCHEMA_JSON));
    }

    private void buildTestFixture() {
        testNodeCharacteristics = new NodeCharacteristics("F8-FD", "Z", true, "75", null, HospitalityIndicator.HYBRID, "YN");
        productHierarchyCharacteristicsRepository.save(testNodeCharacteristics);
    }

    private void deleteTestFixture() {
        productHierarchyCharacteristicsRepository.delete(testNodeCharacteristics);
    }

    private String getNodeCharacteristicsPath() {
        return baseUrl + ":" + port + "/api/producthierarchy/v1/characteristics/{" + PARAM_NODE_ID + "}";
    }

    @Test
    public void shouldReturnTransactionIdAddedToHeaderInResponseHeader() throws JSONException {

        String uuid = getRandomUuid();
        Response actualListingResponse = given()
                .header(appUuidKey, uuid)
                .contentType(ContentType.JSON)
                .when()
                .get(getProductHierarchyListingPath())
                .then().extract().response();

        assertTrue(StringUtils.equals(actualListingResponse.getHeader(appUuidKey), uuid));
    }

    @Test
    public void shouldReturnTransactionIdInResponseHeader() throws JSONException {

        Response listingResponse = given()
                .contentType(ContentType.JSON)
                .when()
                .get(getProductHierarchyListingPath())
                .then().extract().response();

        assertTrue(StringUtils.isNotBlank(listingResponse.getHeader(appUuidKey)));
    }

    @Test
    public void shouldGetHealthEndpoint() {

        given().get(getProductHierarchyHealthPath(healthAPI))
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_HEALTH_RESPONSE_JSON));
    }


    private static String getRandomUuid() {
        return UUID.randomUUID().toString().toUpperCase().replace("-", "");
    }

    private String getProductHierarchyListingPath() {
        return baseUrl + ":" + port + LISTING_PATH;
    }

    private String getProductHierarchyHealthPath(String healthPath) {
        return baseUrl + ":" + port + healthPath;
    }
}
