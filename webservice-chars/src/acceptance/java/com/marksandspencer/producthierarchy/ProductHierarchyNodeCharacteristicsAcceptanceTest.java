package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildPostBodyRequestValues;
import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildTestChildValues;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class ProductHierarchyNodeCharacteristicsAcceptanceTest {

    private static final String PARAM_NODE_ID = "nodeID";

    private static final String GET_NODE_CHARACTERISTICS_SCHEMA_JSON = "contract/raml/responses/get-node-characteristics.schema.json";

    private static final String NODE_TAX_CODES_POST_REQUEST_PATH = "/api/producthierarchy/v1/characteristics/nodeTaxCodes";

    private static final String CONTRACT_RAML_RESPONSES_SUCCESS_JSON = "contract/raml/common/common-success-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_ERROR_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final int INVALID_MAX_NODE_VALUE = 51;

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};


    @Autowired
    private ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @LocalServerPort
    private int port;

    private NodeCharacteristics testNodeCharacteristics;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaProducer kafkaProducer;

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {

        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                embeddedKafka.getBrokersAsString());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JsonSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, "all");

        kafkaProducer = new KafkaProducer<>(props);

    }

    @Before
    public void setup() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

        buildTestFixture();
    }

    @After
    public void tearDown() {
        deleteTestFixture();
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
}
