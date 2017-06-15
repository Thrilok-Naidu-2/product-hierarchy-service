package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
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

import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("dev")
public class DataExtractIntegrationTest {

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

    private static final String dataExtractPath = "/api/producthierarchy/v1/dataextract";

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
    public void shouldStartExtractionWhenStatusEmpty() {
        givenStatusEmpty();

        when()
                .get(getPath())
        .then()
                .statusCode(201)
                .body(containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE));
    }

    @Test
    public void shouldStartExtractionWhenStatusExpired() {
        givenStatusExpired();

        when()
                .get(getPath())
        .then()
                .statusCode(201)
                .body(containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE));
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenStatusStarted() {
        givenStatusStarted();

        when()
                .get(getPath())
        .then()
                .statusCode(201)
                .body(containsString(Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE));
    }

    @Test
    public void shouldProvideBlobUrlWhenExtractionCompleted() throws UnsupportedEncodingException, InterruptedException {
        givenStatusEmpty();

        startExtraction();

        waitForCompletion();

        final String sasUri = sendGetRequestAndReturnContent(getPath());
        final String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");

        final String blobContent = sendGetRequestAndReturnContent(decodedSasUri);

        assertTrue(blobContent.contains(testItemNode.getValue()));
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
        return productHierarchyConfig.getEndpoint() + ":" + port + dataExtractPath;
    }

    private String sendGetRequestAndReturnContent(String path) {
        return when().get(path).then().extract().response().asString();
    }

    private void givenStatusEmpty() {
        ensureStatusEmpty();
    }

    private void givenStatusExpired() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(Constant.EXTRACT_NAME, getTimeOutsideInterval(), Constant.COMPLETED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void givenStatusStarted() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(Constant.EXTRACT_NAME, getCurrentTime(), Constant.STARTED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    private void ensureStatusEmpty() {
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME);
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.delete(dataExtractStatus.getId());
        }
    }

    private Instant getTimeOutsideInterval() {
        return Instant.now().minus(extractInterval + 1, ChronoUnit.HOURS);
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private void startExtraction() {
        when()
                .get(getPath())
                .then()
                .statusCode(201)
                .body(containsString(Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE));
    }

    private void waitForCompletion() {
        Instant start = getCurrentTime();
        Instant expired = start.plus(5, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME);
            if (dataExtractStatus.getExtractStatus().equals(Constant.COMPLETED)) {
                return;
            }
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

}
