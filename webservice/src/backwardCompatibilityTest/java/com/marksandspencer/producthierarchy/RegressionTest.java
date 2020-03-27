package com.marksandspencer.producthierarchy;


import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseBodyDifference;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseDifference;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;

import static com.marksandspencer.utils.backwardcompatibility.compare.ResponseDiffUtil.compareResponses;
import static com.marksandspencer.utils.string.StringUtil.isNullOrEmpty;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")

public class RegressionTest {

    private static final String GET_ALL_PRODUCTHIERARCHY_SERVICES_OPERATION = "/api/producthierarchy/v1/listing";

    private static final String GET_CHILDREN_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATION_BY_NODE_ID_AND_NODE_LEVEL = "/api/producthierarchy/v1/nodes/levels/07/F7-F011110/children/levels/08";

    private static final String GET_PARENT_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATIONS_BY_NODE_ID_AND_NODE_LEVEL = "/api/producthierarchy/v1/nodes/levels/08/F8-F0110/parents/levels/07";

    private static final String POST_PARENTS_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATION_BY_NODE_ID_AND_NODE_LEVEL = "/api/producthierarchy/v1/nodes/levels/08/parents/levels/07";

    private static final String BODY_POST_NODE_ID_JSON = "{\"nodeIds\": [\"F8-F0110\"]}";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private UserConfig userConfig;

    @Value("${primary.endpoint}")
    private String primaryHost;

    @LocalServerPort
    private int port;

    private String path;

    @BeforeEach
    public void doFirst() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = productHierarchyConfig.getEndpoint() + ":" + port;
    }

    @Test
    void shouldGetProductHierarchyListingBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_ALL_PRODUCTHIERARCHY_SERVICES_OPERATION);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_ALL_PRODUCTHIERARCHY_SERVICES_OPERATION);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetChildrenAtLevelForNodeBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_CHILDREN_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATION_BY_NODE_ID_AND_NODE_LEVEL);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_CHILDREN_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATION_BY_NODE_ID_AND_NODE_LEVEL);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetParentAtLevelForNodeBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_PARENT_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATIONS_BY_NODE_ID_AND_NODE_LEVEL);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_PARENT_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATIONS_BY_NODE_ID_AND_NODE_LEVEL);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldPostParentsAtLevelForNodeIdsBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_NODE_ID_JSON).post(path + POST_PARENTS_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATION_BY_NODE_ID_AND_NODE_LEVEL);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_NODE_ID_JSON).post(primaryHost + POST_PARENTS_LEVEL_PRODUCTHIERARCHY_SERVICES_OPERATION_BY_NODE_ID_AND_NODE_LEVEL);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    private void assertBackwardsCompatibility(final ResponseDifference responseDifference) {
        ResponseBodyDifference responseBodyDifference = responseDifference.getResponseBodyDiff();
        if (!isEmpty(responseBodyDifference.getEntriesOnlyOnCandidate())) {
            System.out.println("Warning, Entries Only On Candidate: " + responseBodyDifference.getEntriesOnlyOnCandidate());
        }
        assertAll(
                () -> assertThat("HTTP status:" + responseDifference.getStatusDiff(), isNullOrEmpty(responseDifference.getStatusDiff())),
                () -> assertThat("Entries only on primary:" + responseBodyDifference.getEntriesOnlyOnPrimary(), isEmpty(responseBodyDifference.getEntriesOnlyOnPrimary())),
                () -> assertThat("Entries differing:" + responseBodyDifference.getEntriesDiffering(), isEmpty(responseBodyDifference.getEntriesDiffering()))
        );
    }
}
