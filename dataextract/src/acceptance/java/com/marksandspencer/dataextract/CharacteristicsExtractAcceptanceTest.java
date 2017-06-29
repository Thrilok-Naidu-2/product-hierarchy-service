package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.CharacteristicsExtractConfig;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.characteristics.NodeAttribute;
import com.marksandspencer.dataextract.domain.characteristics.NodeCharacteristics;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.NodeCharacteristicsRepository;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("dev")
public class CharacteristicsExtractAcceptanceTest {

    private static final String EXTRACT_NAME = CharacteristicsExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String DATA_EXTRACT_PATH = "/api/producthierarchy/v1/characteristics/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net/producthierarchyextracts/nodeCharacteristics.json";

    private static final String STATUS_FIELD = "status";

    private static final String RESOURCE_URL_FIELD = "resourceUrl";

    private static final String STARTED_TIME_FIELD = "started";

    private static final String EXPECTED_TIME_FIELD = "expected";

    private static final String CREATED_TIME_FIELD = "created";

    private static final String EXPIRY_TIME_FIELD = "expires";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/characteristics/node-characteristics.schema.json";

    private static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-ongoing-response.schema.json";

    private static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    private static final String NODE_ID_1 = "testNodeId1";

    private static final String NODE_ATTR_GROUP_1_1 = "testNodeAttrGroup11";

    private static final String NODE_ATTR_NAME_1_1 = "testNodeAttrName11";

    private static final String NODE_ATTR_VALUE_1_1 = "testNodeAttrValue11";

    private static final String NODE_ATTR_GROUP_1_2 = "testNodeAttrGroup12";

    private static final String NODE_ATTR_NAME_1_2 = "testNodeAttrName12";

    private static final String NODE_ATTR_GROUP_1_3 = "testNodeAttrGroup13";

    private static final String NODE_ATTR_VALUE_1_3 = "testNodeAttrValue13";

    @LocalServerPort
    private int port;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private NodeCharacteristicsRepository nodeCharacteristicsRepository;

    @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    private NodeCharacteristics testItemNode;

    @Before
    public void setup() {
        buildTestFixture();
    }

    @After
    public void teardown() {
        clearUpTestFixure();
    }

    @Test
    public void shouldStartExtractionWhenFristExtract() {
        givenFirstExtract();

        sendExtractRequestAndAssertStartedResponse();
    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        givenExtractExpired();

        sendExtractRequestAndAssertStartedResponse();
    }

    private void sendExtractRequestAndAssertStartedResponse() {
        ValidatableResponse body =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(RESOURCE_URL_HEAD));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();

        sendExtractRequestAndAssertInProgressResponse();
    }

    private void sendExtractRequestAndAssertInProgressResponse() {
        ValidatableResponse body =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(IN_PROGRESS_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(RESOURCE_URL_HEAD));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        sendExtractRequestAndAssertCompletedResponse();
    }

    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        final String sasUri = getSasUri(completedMessage);

        ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(EXTRACT_CONTENT_SCHEMA_JSON));

        NodeCharacteristics[] nodes =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(NodeCharacteristics[].class);

        assertThat(nodes.length, greaterThanOrEqualTo(1));
        assertTrue((asList(nodes).contains(testItemNode)));
    }

    private ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        ValidatableResponse completedMessage =
                when()
                        .get(getPath())
                .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(RESOURCE_URL_HEAD));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
    }

    private void buildTestFixture() {
        createTestNode();
        ensureStatusEmpty();
    }

    private void createTestNode() {
        List<NodeAttribute> attributes = new ArrayList<>(3);
        addAtribute(attributes, NODE_ATTR_GROUP_1_1, NODE_ATTR_NAME_1_1, NODE_ATTR_VALUE_1_1);
        addAtribute(attributes, NODE_ATTR_GROUP_1_2, NODE_ATTR_NAME_1_2, null);
        addAtribute(attributes, NODE_ATTR_GROUP_1_3, null, NODE_ATTR_VALUE_1_3);

        testItemNode = new NodeCharacteristics(NODE_ID_1, attributes);

        nodeCharacteristicsRepository.save(testItemNode);
    }

    private void clearUpTestFixure() {
        deleteTestNode();
        ensureStatusEmpty();
    }

    private void deleteTestNode() {
        nodeCharacteristicsRepository.delete(testItemNode.getId());
    }

    private void addAtribute(List<NodeAttribute> attributes, String group, String name, String value) {
        NodeAttribute nodeAttribute = new NodeAttribute(group, name, value);
        attributes.add(nodeAttribute);
    }

    private String getPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + DATA_EXTRACT_PATH;
    }

    private String getSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");

        return decodedSasUri;
    }

    private void givenFirstExtract() {
        ensureStatusEmpty();
    }

    private void givenExtractExpired() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(EXTRACT_NAME, getTimeOutsideInterval(), COMPLETED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenExtractStarted() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(EXTRACT_NAME, getCurrentTime(), STARTED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void ensureStatusEmpty() {
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(EXTRACT_NAME);
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.delete(dataExtractStatus.getId());
        }
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(extractInterval + 1, HOURS);
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    private void waitForCompletion() {
        Instant start = getCurrentTime();
        Instant expired = start.plus(5, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(EXTRACT_NAME);
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    private void assertStartAndExpectedTime(ValidatableResponse body) {
        String started = body.extract().path(STARTED_TIME_FIELD);
        String expected = body.extract().path(EXPECTED_TIME_FIELD);

        Instant startedAt = Instant.parse(started);
        Instant expectedAt = Instant.parse(expected);

        assertEquals(estimatedTimeToCreateInSec, ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(extractInterval, ChronoUnit.HOURS.between(createdAt, expiresAt));
    }

}
