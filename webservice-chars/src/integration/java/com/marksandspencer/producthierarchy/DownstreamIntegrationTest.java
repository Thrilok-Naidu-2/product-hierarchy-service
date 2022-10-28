package com.marksandspencer.producthierarchy;


import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ActiveProfiles("integrationtest")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class DownstreamIntegrationTest {

    private static final String PARAM_NODE_ID = "nodeID";

    private static final String GET_NODE_CHARACTERISTICS_SCHEMA_JSON = "contract/raml/responses/get-node-characteristics.schema.json";


    @Autowired
    private ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    @Autowired
    private UserConfig userConfig;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @LocalServerPort
    private int port;




    private NodeCharacteristics testNodeCharacteristics;

    @BeforeEach
    public void setUp() {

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
                .pathParam(PARAM_NODE_ID, "F2-FD")
                .when()
                .get(getNodeCharacteristicsPath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_NODE_CHARACTERISTICS_SCHEMA_JSON));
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

}
