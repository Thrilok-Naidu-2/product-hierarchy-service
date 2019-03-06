package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildPostBodyRequestValues;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.is;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class DownstreamIntegrationTest {

    private static final String PARAM_NODE_ID = "nodeID";

    private static final String GET_NODE_CHARACTERISTICS_SCHEMA_JSON = "contract/raml/responses/get-node-characteristics.schema.json";

    private static final String NODE_TAX_CODES_POST_REQUEST_PATH = "/api/producthierarchy/v1/characteristics/nodeTaxCodes";

    private static final String CONTRACT_RAML_RESPONSES_SUCCESS_JSON = "contract/raml/common/common-success-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_ERROR_JSON = "contract/raml/common/common-error-response.schema.json";

    @Autowired
    private ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @LocalServerPort
    private int port;

    @Value("${kafka.topic}")
    private String topic;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private static KafkaTemplate<NodeCharacteristics, String> template;

    private NodeCharacteristics testNodeCharacteristics;

    @BeforeEach
    public void setUp() {
        this.template = buildKafkaTemplate();
        this.template.setDefaultTopic(topic);

        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

        buildTestFixture();
    }

    @AfterEach
    public void tearDown() throws Exception {
        deleteTestFixture();
        Thread.sleep(10000);
    }

    private KafkaTemplate<NodeCharacteristics, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<NodeCharacteristics, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @Test
    public void shouldGetCharacteristicsForNode() {
        given()
                .pathParam(PARAM_NODE_ID, "F2-FD")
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

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(nodeTaxCodes))
                .when()
                .post(getNodeCharacteristicsTaxCodeUpdatePath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_SUCCESS_JSON))
                .body("message", is("The Node Ids: " +  Arrays.toString(nodeIds.toArray()) + " with Tax codes have been successfully sent for update"));

    }

    @Test
    public void shouldReturn400IfNoNodeTaxCodeSentForPostRequest() {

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
        testNodeCharacteristics = new NodeCharacteristics("F2-FD", "Z", true, "75", null, HospitalityIndicator.HYBRID, "YN");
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
}
