package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.reponse.ResponseStatus;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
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

import static com.marksandspencer.dataextract.configuration.Constant.COMPLETED;
import static com.marksandspencer.dataextract.configuration.Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;
import static com.marksandspencer.dataextract.configuration.Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE;
import static com.marksandspencer.dataextract.configuration.Constant.EXTRACT_NAME;
import static com.marksandspencer.dataextract.configuration.Constant.STARTED;
import static io.restassured.RestAssured.when;
import static java.time.temporal.ChronoUnit.HOURS;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.containsString;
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
public class DataExtractIntegrationTest {

    private static final int HTTP_CODE_OK = 200;

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String LEVEL_ORGANISATION = "01";

    private static final String LEVEL_BUSINESS_GROUP = "02";

    private static final String LEVEL_BUSINESS_UNIT = "03";

    private static final String LEVEL_DEPARTMENT_GROUP = "04";

    private static final String LEVEL_DEPARTMENT = "05";

    private static final String LEVEL_SUB_CATEGORY = "06";

    private static final String LEVEL_RANGE = "07";

    private static final String LEVEL_ITEM = "08";

    private static final String RANGE_VALUE_1 = "testRangeValue1";

    private static final String RANGE_DESCRIPTION_1 = "testRangeDescription1";

    private static final String SUBCATEGORY_VALUE_1 = "testSubcategoryValue1";

    private static final String SUBCATEGORY_DESCRIPTION_1 = "testSubcategoryDescription1";

    private static final String DEPARTMENT_VALUE_1 = "testDepartmentValue1";

    private static final String DEPARTMENT_DESCRIPTION_1 = "testDepartmentDescription1";

    private static final String DEPARTMENT_GROUP_VALUE_1 = "testDepartmentGroupValue1";

    private static final String DEPARTMENT_GROUP_DESCRIPTION_1 = "testDepartmentGroupDescription1";

    private static final String BUSINESS_UNIT_VALUE_1 = "testBusinessUnitValue1";

    private static final String BUSINESS_UNIT_DESCRIPTION_1 = "testBusinessUnitDescription1";

    private static final String BUSINESS_GROUP_VALUE_1 = "testBusinessGroupValue1";

    private static final String BUSINESS_GROUP_DESCRIPTION_1 = "testBusinessGroupDescription1";

    private static final String ORGANISATION_VALUE_1 = "testOrganisationValue1";

    private static final String ORGANISATION_DESCRIPTION_1 = "testOrganisationDescription1";

    private static final String ITEM_VALUE_1 = "testItemValue1";

    private static final String ITEM_DESCRIPTION_1 = "testItemDescription1";

    private static final String DATA_EXTRACT_PATH = "/api/producthierarchy/v1/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net/producthierarchyextractcontainer/producthierarchy.json";

    private static final String STATUS_FIELD = "status";

    private static final String MESSAGE_FIELD = "message";

    private static final String RESOURCE_URL_FIELD = "resourceUrl";

    private static final String STARTED_TIME_FIELD = "started";

    private static final String EXPECTED_TIME_FIELD = "expected";

    private static final String CREATED_TIME_FIELD = "created";

    private static final String EXPIRY_TIME_FIELD = "expires";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/blob/nodes-with-parents.schema.json";

    private static final String IN_PROGRESS_RESPONSE_SCHEMA_JSON = "contract/raml/get-dataextract-inprogress-response.schema.json";

    private static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/get-dataextract-completed-response.schema.json";

    @LocalServerPort
    private int port;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Value("${blob.extractInterval}")
    private int extractInterval;

    private ProductHierarchyNode testItemNode;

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
                        .body(STATUS_FIELD, is(ResponseStatus.STARTED.name()))
                        .body(MESSAGE_FIELD, is(DATA_EXTRACTION_HAS_STARTED_MESSAGE))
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
                        .body(STATUS_FIELD, is(ResponseStatus.IN_PROGRESS.name()))
                        .body(MESSAGE_FIELD, is(DATA_EXTRACTION_NOT_COMPLETED_MESSAGE))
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

        ProductHierarchyNode[] nodes =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(ProductHierarchyNode[].class);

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
                        .body(STATUS_FIELD, is(ResponseStatus.COMPLETED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(RESOURCE_URL_HEAD));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
    }

    private void buildTestFixture() {
        createTestNode();
        ensureStatusEmpty();
    }

    private void createTestNode() {
        List<NodeData> parents = new ArrayList<>(7);
        addParentNode(parents, RANGE_VALUE_1, LEVEL_RANGE, RANGE_DESCRIPTION_1);
        addParentNode(parents, SUBCATEGORY_VALUE_1, LEVEL_SUB_CATEGORY, SUBCATEGORY_DESCRIPTION_1);
        addParentNode(parents, DEPARTMENT_VALUE_1, LEVEL_DEPARTMENT, DEPARTMENT_DESCRIPTION_1);
        addParentNode(parents, DEPARTMENT_GROUP_VALUE_1, LEVEL_DEPARTMENT_GROUP, DEPARTMENT_GROUP_DESCRIPTION_1);
        addParentNode(parents, BUSINESS_UNIT_VALUE_1, LEVEL_BUSINESS_UNIT, BUSINESS_UNIT_DESCRIPTION_1);
        addParentNode(parents, BUSINESS_GROUP_VALUE_1, LEVEL_BUSINESS_GROUP, BUSINESS_GROUP_DESCRIPTION_1);
        addParentNode(parents, ORGANISATION_VALUE_1, LEVEL_ORGANISATION, ORGANISATION_DESCRIPTION_1);

        testItemNode = new ProductHierarchyNode(ITEM_VALUE_1, LEVEL_ITEM, ITEM_DESCRIPTION_1, parents);

        productHierarchyRepository.save(testItemNode);
    }

    private void clearUpTestFixure() {
        deleteTestNode();
        ensureStatusEmpty();
    }

    private void deleteTestNode() {
        productHierarchyRepository.delete(testItemNode.getValue());
    }

    private void addParentNode(final List<NodeData> parents, final String value, final String level, final String description) {
        NodeData parentNode = new NodeData(value, level, description);
        parents.add(parentNode);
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
        when()
                .get(getPath())
        .then()
                .statusCode(HTTP_CODE_ACCEPTED)
                .body(containsString(DATA_EXTRACTION_HAS_STARTED_MESSAGE));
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

        assertEquals(productHierarchyConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    private void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(extractInterval, ChronoUnit.HOURS.between(createdAt, expiresAt));
    }



}
