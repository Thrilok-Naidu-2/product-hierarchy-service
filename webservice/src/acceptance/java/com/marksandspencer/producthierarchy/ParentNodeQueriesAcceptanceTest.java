package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.SecurityConfig;
import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyTreeFactory;
import io.restassured.RestAssured;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ParentNodeQueriesAcceptanceTest {

    private static final boolean DEBUG = false;

    private static final HierarchyLevel[] HIERARCHY_LEVELS = HierarchyLevel.values();

    private static final int NUM_OF_LEVELS = 8;

    private static final int LEVEL_1 = 1;

    private static final int LEVEL_2 = 2;

    private static final int LEVEL_3 = 3;

    private static final int LEVEL_4 = 4;

    private static final int LEVEL_5 = 5;

    private static final int LEVEL_6 = 6;

    private static final int LEVEL_7 = 7;

    private static final int LEVEL_8 = 8;

    private static final int TEST_TREE_BREADTH = 2;

    private static final String PARAM_NODE_LEVEL = "nodeLevel";

    private static final String PARAM_NODE_VALUE = "nodeValue";

    private static final String PARAM_PARENT_NODE_LEVEL = "parentLevel";

    private static final String GET_PARENT_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/parents/levels/{" + PARAM_PARENT_NODE_LEVEL + "}";

    private static final String GET_PARENT_NODE_SCHEMA_JSON = "contract/raml/get-parent-node.schema.json";

    private static final String ERROR_SCHEMA_JSON = "contract/raml/common-error-response.schema.json";

    private static final String NOT_EXISTING_NODE_VALUE = "mfsTestNotExistingNodeValue";

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private SecurityConfig securityConfig;

    @LocalServerPort
    private int port;

    private List<ProductHierarchyNode> testNodes;

    private ProductHierarchyNode defaultNode;

    @Before
    public void setup() {
        assertEquals(NUM_OF_LEVELS, HIERARCHY_LEVELS.length);

        final SecurityConfig.User user = securityConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

        buildTestFixture();
    }

    @After
    public void tearDown() {
        deleteTestFixture();
    }

    @Test
    public void shouldGetAnyParentForLevel8Node() {
        getParentForNode(LEVEL_8, LEVEL_1);
        getParentForNode(LEVEL_8, LEVEL_2);
        getParentForNode(LEVEL_8, LEVEL_3);
        getParentForNode(LEVEL_8, LEVEL_4);
        getParentForNode(LEVEL_8, LEVEL_5);
        getParentForNode(LEVEL_8, LEVEL_6);
        getParentForNode(LEVEL_8, LEVEL_7);
    }

    @Test
    public void shouldGetAnyParentForLevel7Node() {
        getParentForNode(LEVEL_7, LEVEL_1);
        getParentForNode(LEVEL_7, LEVEL_2);
        getParentForNode(LEVEL_7, LEVEL_3);
        getParentForNode(LEVEL_7, LEVEL_4);
        getParentForNode(LEVEL_7, LEVEL_5);
        getParentForNode(LEVEL_7, LEVEL_6);
    }

    @Test
    public void shouldGetAnyParentForLevel6Node() {
        getParentForNode(LEVEL_6, LEVEL_1);
        getParentForNode(LEVEL_6, LEVEL_2);
        getParentForNode(LEVEL_6, LEVEL_3);
        getParentForNode(LEVEL_6, LEVEL_4);
        getParentForNode(LEVEL_6, LEVEL_5);
    }

    @Test
    public void shouldGetAnyParentForLevel5Node() {
        getParentForNode(LEVEL_5, LEVEL_1);
        getParentForNode(LEVEL_5, LEVEL_2);
        getParentForNode(LEVEL_5, LEVEL_3);
        getParentForNode(LEVEL_5, LEVEL_4);
    }

    @Test
    public void shouldGetAnyParentForLevel4Node() {
        getParentForNode(LEVEL_4, LEVEL_1);
        getParentForNode(LEVEL_4, LEVEL_2);
        getParentForNode(LEVEL_4, LEVEL_3);
    }

    @Test
    public void shouldGetAnyParentForLevel3Node() {
        getParentForNode(LEVEL_3, LEVEL_1);
        getParentForNode(LEVEL_3, LEVEL_2);
    }

    @Test
    public void shouldGetAnyParentForLevel2Node() {
        getParentForNode(LEVEL_2, LEVEL_1);
    }

    private void getParentForNode(int nodeLevel, int parentLevel) {
        String nodeValue = getDefaultValue(nodeLevel);
        String nodeLevelCode = getLevelCode(nodeLevel);
        String nodeDescription = getDefaultDescription(nodeLevel);

        if (DEBUG) {
            System.out.println("nodeValue: " + nodeValue);
            System.out.println("nodeLevelCode: " + nodeLevelCode);
            System.out.println("nodeDescription: " + nodeDescription);
        }

        String parentValue = getDefaultValue(parentLevel);
        String parentLevelCode = getLevelCode(parentLevel);
        String parentDescription = getDefaultDescription(parentLevel);

        if (DEBUG) {
            System.out.println("parentValue: " + parentValue);
            System.out.println("parentLevelCode: " + parentLevelCode);
            System.out.println("parentDescription: " + parentDescription);
        }

        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, nodeValue)
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_PARENT_NODE_LEVEL, parentLevelCode)
        .when()
                .get(getParentAtLevelPath())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_JSON))
                .body("value", is(nodeValue))
                .body("level", is(nodeLevelCode))
                .body("description", is(nodeDescription))
                .body("parent.value", is(parentValue))
                .body("parent.level", is(parentLevelCode))
                .body("parent.description", is(parentDescription));
    }

    @Test
    public void shouldReturn404IfChildNodeDoesNotExist() {
        get404IfChildNodeDoesNotExist(LEVEL_8, LEVEL_7);
        get404IfChildNodeDoesNotExist(LEVEL_7, LEVEL_6);
        get404IfChildNodeDoesNotExist(LEVEL_6, LEVEL_5);
        get404IfChildNodeDoesNotExist(LEVEL_5, LEVEL_4);
        get404IfChildNodeDoesNotExist(LEVEL_4, LEVEL_3);
        get404IfChildNodeDoesNotExist(LEVEL_3, LEVEL_2);
        get404IfChildNodeDoesNotExist(LEVEL_2, LEVEL_1);
    }

    private void get404IfChildNodeDoesNotExist(int nodeLevel, int parentLevel) {
        String nodeValue = NOT_EXISTING_NODE_VALUE;
        String nodeLevelCode = getLevelCode(nodeLevel);
        String parentLevelCode = getLevelCode(parentLevel);

        sendQueryAssert404(nodeValue, nodeLevelCode, parentLevelCode);
    }

    @Test
    public void shouldReturn404IfParentNodeDoesNotExist() {
        get404IfParentNodeDoesNotExist(LEVEL_8, LEVEL_7);
        get404IfParentNodeDoesNotExist(LEVEL_7, LEVEL_6);
        get404IfParentNodeDoesNotExist(LEVEL_6, LEVEL_5);
        get404IfParentNodeDoesNotExist(LEVEL_5, LEVEL_4);
        get404IfParentNodeDoesNotExist(LEVEL_4, LEVEL_3);
        get404IfParentNodeDoesNotExist(LEVEL_3, LEVEL_2);
        get404IfParentNodeDoesNotExist(LEVEL_2, LEVEL_1);
    }

    private void get404IfParentNodeDoesNotExist(int nodeLevel, int parentLevel) {
        resetTestFixtureWithoutLevel(parentLevel);

        String nodeValue = getDefaultValue(nodeLevel);
        String nodeLevelCode = getLevelCode(nodeLevel);
        String parentLevelCode = getLevelCode(parentLevel);

        sendQueryAssert404(nodeValue, nodeLevelCode, parentLevelCode);
    }

    private void sendQueryAssert404(String nodeValue, String nodeLevelCode, String parentLevelCode) {
        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, nodeValue)
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_PARENT_NODE_LEVEL, parentLevelCode)
        .when()
                .get(getParentAtLevelPath())
        .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));
    }

    private void buildTestFixture() {
        testNodes = ProductHierarchyTreeFactory.buildFullTree(TEST_TREE_BREADTH);
        int defaultIndex = randomIndex(testNodes);
        defaultNode = testNodes.get(defaultIndex);

        if (DEBUG) {
            System.out.println("defaultIndex: " + defaultIndex);
            System.out.println("defaultNode: " + defaultNode);
            System.out.println("testNodes: ");
            testNodes.forEach(phn -> System.out.println(phn));
        }

        productHierarchyRepository.save(testNodes);
    }

    private int randomIndex(List<ProductHierarchyNode> testNodes) {
        return ThreadLocalRandom.current().nextInt(0, testNodes.size()); //Just an extra bit, not essential. Just to be sure the tests don't return false positives for some fixed values
    }

    private void deleteTestFixture() {
        productHierarchyRepository.delete(testNodes);
    }

    private void resetTestFixtureWithoutLevel(int missingLevel) {
        deleteTestFixture();
        buildTestFixture();

        testNodes.forEach(tn -> tn.getParents().remove(parentIndex(missingLevel)));
        int defaultIndex = randomIndex(testNodes);
        defaultNode = testNodes.get(defaultIndex);
        productHierarchyRepository.save(testNodes);
    }

    private String getParentAtLevelPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + GET_PARENT_AT_LEVEL_PATH;
    }

    private boolean isBaseLevel(int level) {
        return level == LEVEL_8;
    }

    private int parentIndex(int level) {
        return NUM_OF_LEVELS - level - 1;
    }

    private String getDefaultValue(int level) {
        if (isBaseLevel(level)) {
            return defaultNode.getValue();
        } else {
            return defaultNode.getParents().get(parentIndex(level)).getValue();
        }
    }

    private String getDefaultDescription(int level) {
        if (isBaseLevel(level)) {
            return defaultNode.getDescription();
        } else {
            return defaultNode.getParents().get(parentIndex(level)).getDescription();
        }
    }

    private String getLevelCode(int level) {
        return HIERARCHY_LEVELS[level - 1].getCode();
    }
}
