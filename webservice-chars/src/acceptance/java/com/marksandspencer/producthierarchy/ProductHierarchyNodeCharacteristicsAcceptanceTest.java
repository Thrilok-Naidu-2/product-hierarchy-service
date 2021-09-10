package com.marksandspencer.producthierarchy;

import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.json.JSONException;
import org.junit.Assert;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildPostBodyRequestValues;
import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildTestChildValues;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class ProductHierarchyNodeCharacteristicsAcceptanceTest {

    private static final String PARAM_NODE_ID = "nodeID";

    private static final String GET_NODE_CHARACTERISTICS_SCHEMA_JSON = "contract/raml/responses/get-node-characteristics.schema.json";

    private static final String LISTING_PATH = "/api/producthierarchy/v1/characteristics/listing";

    private static final String NODE_TAX_CODES_POST_REQUEST_PATH = "/api/producthierarchy/v1/characteristics/nodeTaxCodes";

    private static final String CONTRACT_RAML_RESPONSES_SUCCESS_JSON = "contract/raml/common/common-success-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_ERROR_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final int INVALID_MAX_NODE_VALUE = 51;

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String CONTRACT_RAML_HEALTH_RESPONSE_JSON = "contract/raml/responses/get-health-response.schema.json";

    private String healthAPI = "/actuator/producthierarchychars/health/readiness";

    @Value("${producthierarchy.uuid.key:x-transaction-id}")
    private String appUuidKey;

    @Autowired
    private ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @LocalServerPort
    private int port;

    private NodeCharacteristics testNodeCharacteristics;

    @Value("${kafka.topic}")
    private String topic;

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

        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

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

    @Test
    public void shouldGetSuccessResponseForNodeTaxCodesUpdate() {
        List<NodeTaxCode> nodeTaxCodes = asList(new NodeTaxCode("node1", "tax1"), new NodeTaxCode("node2", "tax2"));
        List<String> nodeIds = nodeTaxCodes.stream().map(nodeTaxCode -> nodeTaxCode.getNodeId()).collect(Collectors.toList());

        String s = buildPostBodyRequestValues(nodeTaxCodes);

        given()
                .contentType(ContentType.JSON)
                .body(s)
                .when()
                .post(getNodeCharacteristicsTaxCodeUpdatePath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_SUCCESS_JSON))
                .body("message", is("The Node Ids: " +  Arrays.toString(nodeIds.toArray()) + " with Tax codes have been successfully sent for update"));

    }

    @Test
    public void shouldReturn400IfNodeIdsExceedMaxAllowedForUpdate() {

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(buildTestChildValues(INVALID_MAX_NODE_VALUE)))
                .when()
                .post(getNodeCharacteristicsTaxCodeUpdatePath())
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_JSON));
    }


    @Test
    public void shouldReturn400IfNoNodeTaxCodeSentForUpdate() {

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(null))
                .when()
                .post(getNodeCharacteristicsTaxCodeUpdatePath())
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_JSON));

    }

    private void buildTestFixture() {
        testNodeCharacteristics = new NodeCharacteristics("F8-FD", "Z", true, "75", null, HospitalityIndicator.HYBRID, "YN");
        productHierarchyCharacteristicsRepository.save(testNodeCharacteristics);
    }

    private void deleteTestFixture() {
        productHierarchyCharacteristicsRepository.delete(testNodeCharacteristics);
    }

    private String getNodeCharacteristicsPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + "/api/producthierarchy/v1/characteristics/{" + PARAM_NODE_ID + "}";
    }

    private String getNodeCharacteristicsTaxCodeUpdatePath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + NODE_TAX_CODES_POST_REQUEST_PATH;
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        validationResults.forEach(validationResult -> System.out.println(validationResult));
        assertTrue(validationResults.isEmpty());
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

        Assert.assertTrue(StringUtils.equals(actualListingResponse.getHeader(appUuidKey), uuid));
    }

    @Test
    public void shouldReturnTransactionIdInResponseHeader() throws JSONException {

        Response listingResponse = given()
                .contentType(ContentType.JSON)
                .when()
                .get(getProductHierarchyListingPath())
                .then().extract().response();

        Assert.assertTrue(StringUtils.isNotBlank(listingResponse.getHeader(appUuidKey)));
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
        return productHierarchyConfig.getEndpoint() + ":" + port + LISTING_PATH;
    }

    private String getProductHierarchyHealthPath(String healthPath)
    {
        return productHierarchyConfig.getEndpoint() + ":" + port + healthPath;
    }
}
