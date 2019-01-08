package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import com.marksandspencer.producthierarchy.domain.ProductHierarchy;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyIntegrityData;
import com.marksandspencer.producthierarchy.factory.ProductHierarchyFactory;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyIntegrityDataRepository;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DownstreamIntegrationTest {

    private static final String COUNT_PATH = "/count/";

    private static final String DATA_INTEGRITY_PATH = "/data/integrity/";

    private final String fromDateStr = "28-05-2018";

    private final String toDateStr = "29-05-2018";


    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    private ProductHierarchyIntegrityDataRepository productHierarchyIntegrityDataRepository;


    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    private MongoTemplate mongoTemplate;

    @LocalServerPort
    private int port;

    private String path;

    private int initialData;

    private List<ProductHierarchy> newlyCreatedProductHierarchies;

    private List<ProductHierarchyIntegrityData> productHierarchyIntegrityDatas;

    private ProductHierarchyIntegrityData testIntegrityDataService = buildTestIntegrityDataService();

    private ProductHierarchyIntegrityData buildTestIntegrityDataService() {
        return ProductHierarchyFactory.getProductHierarchyIntegrityData();
    }

    private ProductHierarchy testProductHierarchies = buildTestProductHierarchies();

    private ProductHierarchy buildTestProductHierarchies() {
        return ProductHierarchyFactory.getProductHierarchy();
    }

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

    private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCTHIERARCHY_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-producthierarchy-integrity-data-200.schema.json";

    public static final String QUERY_PARAM_FROMDATE = "fromDate";

    public static final String QUERY_PARAM_TODATE = "toDate";

    private static final String META_SERVICE_GETTABDATA_PATH = "/api/meta/gettabdata";

    private String baseUrl = "http://localhost:";

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        path = productHierarchyConfig.getEndpoint() + ":" + port + "/api/meta/v1";
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        newlyCreatedProductHierarchies = new ArrayList<>();

        initialData = (int) productHierarchyRepository.count();
        productHierarchyRepository.save(testProductHierarchies);
        newlyCreatedProductHierarchies.add(testProductHierarchies);

        productHierarchyIntegrityDatas = new ArrayList<>();
        productHierarchyIntegrityDatas.add(testIntegrityDataService);
        productHierarchyIntegrityDataRepository.saveAll(productHierarchyIntegrityDatas);
    }

    @AfterEach
    public void tearDown() {
        if (newlyCreatedProductHierarchies != null && newlyCreatedProductHierarchies.size() > 0) {
            productHierarchyRepository.deleteAll(newlyCreatedProductHierarchies);
        }
    }

    @Test
    public void getProductHierarchiesCount() {
        given()
                .config(relaxedValidationConfig)
                .when()
                .get(path + COUNT_PATH)
                .then()
                .statusCode(200)
                .body("count", equalTo(initialData + newlyCreatedProductHierarchies.size()));
    }


    @Test
    public void shouldGetProductHierarchyIntegrityDataListForDateRange() {
        given()
                .config(relaxedValidationConfig)
                .queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
                .queryParam(QUERY_PARAM_TODATE, toDateStr)
                .when()
                .get(path + DATA_INTEGRITY_PATH)
                .then().statusCode(HttpStatus.SC_OK)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCTHIERARCHY_INTEGRITY_DATA_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGetInternalServerErrorByProductHierarchyIntegrityDataListForMissingQueryParam() {
        given()
                .config(relaxedValidationConfig)
                .queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
                .when()
                .post(path + DATA_INTEGRITY_PATH)
                .then()
                .statusCode(SC_INTERNAL_SERVER_ERROR);

    }

    @Test
    public void shouldPostProductHierarchyIntegrityDataListForDateRange() {
        File file = new File(Thread.currentThread().getContextClassLoader().getResource("test-data.csv").getFile());
        given()
                .config(relaxedValidationConfig)
                .multiPart(file)
                .queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
                .queryParam(QUERY_PARAM_TODATE, toDateStr)
                .when()
                .post(path + DATA_INTEGRITY_PATH)
                .then().statusCode(HttpStatus.SC_OK)
                .body("status", equalTo("Completed"));
    }

    @Test
    public void shouldThrowErrorIfFileIsMissingPostProductHierarchyIntegrityDataListForDateRange() {
        given()
                .config(relaxedValidationConfig)
                .queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
                .queryParam(QUERY_PARAM_TODATE, toDateStr)
                .when()
                .post(path + DATA_INTEGRITY_PATH)
                .then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
    }

    @Test()
    public void shouldGetTabData() {
        given()
                .config(relaxedValidationConfig)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                .get(baseUrl + port + META_SERVICE_GETTABDATA_PATH)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(Matchers.containsString("tabData"));
    }

}