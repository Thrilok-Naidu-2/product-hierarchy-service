package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyTreeFactory;
import com.marksandspencer.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.hamcrest.Matchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildPostBodyRequestValues;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.CoreMatchers.hasItem;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class ParentNodeQueriesAcceptanceTest {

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

    private static final String GET_PARENT_AT_LEVEL_MULTIPLE_CHILD_NODES_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/parents/levels/{" + PARAM_PARENT_NODE_LEVEL + "}";

    private static final String GET_PARENT_NODE_SCHEMA_JSON = "contract/raml/responses/get-parent-node.schema.json";

    private static final String GET_PARENT_NODE_SCHEMA_FOR_MULTIPLE_CHILD_NODES_JSON = "contract/raml/responses/get-parent-nodes-multiple-child-nodes.schema.json";

    private static final String ERROR_SCHEMA_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final String NOT_EXISTING_NODE_VALUE = "mfsTestNotExistingNodeValue";

    private static final String NOT_EXISTING_NODE_VALUE1 = "mfsTestNotExistingNodeValue1";

    private static final int TEST_DEFAULT_NODE_SIZE = 3;

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private List<ProductHierarchyNode> defaultNodes;

    private static final String VALUE = "value";

    private static final String LEVEL = "level";

    private static final String DESCRIPTION = "description";

    private static final String PARENT_VALUE = "parent.value";

    private static final String PARENT_LEVEL = "parent.level";

    private static final String PARENT_DESCRIPTION = "parent.description";

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private UserConfig userConfig;

    @LocalServerPort
    private int port;

    private List<ProductHierarchyNode> testNodes;

    private ProductHierarchyNode defaultNode;

    @Before
    public void setup() {
        assertEquals(NUM_OF_LEVELS, HIERARCHY_LEVELS.length);

        final UserConfig.User user = userConfig.getUser();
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

        String parentValue = getDefaultValue(parentLevel);
        String parentLevelCode = getLevelCode(parentLevel);
        String parentDescription = getDefaultDescription(parentLevel);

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
                .body(VALUE, is(nodeValue))
                .body(LEVEL, is(nodeLevelCode))
                .body(DESCRIPTION, is(nodeDescription))
                .body(PARENT_VALUE, is(parentValue))
                .body(PARENT_LEVEL, is(parentLevelCode))
                .body(PARENT_DESCRIPTION, is(parentDescription));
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

    @Test
    public void shouldGetAnyParentForMultipleLevel8Nodes() {
        getParentForMultipleInputChildNodes(LEVEL_8, LEVEL_1);
        getParentForMultipleInputChildNodes(LEVEL_8, LEVEL_2);
        getParentForMultipleInputChildNodes(LEVEL_8, LEVEL_3);
        getParentForMultipleInputChildNodes(LEVEL_8, LEVEL_4);
        getParentForMultipleInputChildNodes(LEVEL_8, LEVEL_5);
        getParentForMultipleInputChildNodes(LEVEL_8, LEVEL_6);
        getParentForMultipleInputChildNodes(LEVEL_8, LEVEL_7);
    }

    @Test
    public void shouldGetAnyParentForMultipleLevel7Nodes() {
        getParentForMultipleInputChildNodes(LEVEL_7, LEVEL_1);
        getParentForMultipleInputChildNodes(LEVEL_7, LEVEL_2);
        getParentForMultipleInputChildNodes(LEVEL_7, LEVEL_3);
        getParentForMultipleInputChildNodes(LEVEL_7, LEVEL_4);
        getParentForMultipleInputChildNodes(LEVEL_7, LEVEL_5);
        getParentForMultipleInputChildNodes(LEVEL_7, LEVEL_6);
    }

    @Test
    public void shouldGetAnyParentForMultipleLevel6Nodes() {
        getParentForMultipleInputChildNodes(LEVEL_6, LEVEL_1);
        getParentForMultipleInputChildNodes(LEVEL_6, LEVEL_2);
        getParentForMultipleInputChildNodes(LEVEL_6, LEVEL_3);
        getParentForMultipleInputChildNodes(LEVEL_6, LEVEL_4);
        getParentForMultipleInputChildNodes(LEVEL_6, LEVEL_5);
    }

    @Test
    public void shouldGetAnyParentForMultipleLevel5Nodes() {
        getParentForMultipleInputChildNodes(LEVEL_5, LEVEL_1);
        getParentForMultipleInputChildNodes(LEVEL_5, LEVEL_2);
        getParentForMultipleInputChildNodes(LEVEL_5, LEVEL_3);
        getParentForMultipleInputChildNodes(LEVEL_5, LEVEL_4);
    }

    @Test
    public void shouldGetAnyParentForMultipleLevel4Nodes() {
        getParentForMultipleInputChildNodes(LEVEL_4, LEVEL_1);
        getParentForMultipleInputChildNodes(LEVEL_4, LEVEL_2);
        getParentForMultipleInputChildNodes(LEVEL_4, LEVEL_3);
    }

    @Test
    public void shouldGetAnyParentForMultipleLevel3Nodes() {
        getParentForMultipleInputChildNodes(LEVEL_3, LEVEL_1);
        getParentForMultipleInputChildNodes(LEVEL_3, LEVEL_2);
    }

    @Test
    public void shouldGetAnyParentForMultipleLevel2Nodes() {
        getParentForMultipleInputChildNodes(LEVEL_2, LEVEL_1);
    }

    private void getParentForMultipleInputChildNodes(int nodeLevel, int parentLevel) {
        String nodeLevelCode = getLevelCode(nodeLevel);
        String nodeValue1 = getDefaultValue(nodeLevel, 0);
        String nodeDescription1 = getDefaultDescription(nodeLevel, 0);
        String nodeValue2 = getDefaultValue(nodeLevel, 1);
        String nodeDescription2 = getDefaultDescription(nodeLevel, 1);
        String nodeValue3 = getDefaultValue(nodeLevel, 2);
        String nodeDescription3 = getDefaultDescription(nodeLevel, 2);

        String parentLevelCode = getLevelCode(parentLevel);
        String parentValue1 = getDefaultValue(parentLevel, 0);
        String parentDescription1 = getDefaultDescription(parentLevel, 0);
        String parentValue2 = getDefaultValue(parentLevel, 1);
        String parentDescription2 = getDefaultDescription(parentLevel, 1);
        String parentValue3 = getDefaultValue(parentLevel, 2);
        String parentDescription3 = getDefaultDescription(parentLevel, 2);



        given()
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_PARENT_NODE_LEVEL, parentLevelCode)
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(nodeValue1, nodeValue2, nodeValue3))
        .when()
                .post(getParentAtLevelForMultipleChildNodesPath())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_FOR_MULTIPLE_CHILD_NODES_JSON))
                .body(VALUE, hasItems(nodeValue1, nodeValue2, nodeValue3))
                .body(LEVEL, hasItem(nodeLevelCode))
                .body(DESCRIPTION, hasItems(nodeDescription1, nodeDescription2, nodeDescription3))
                .body(PARENT_VALUE, hasItems(parentValue1, parentValue2, parentValue3 ))
                .body(PARENT_LEVEL, hasItem(parentLevelCode))
                .body(PARENT_DESCRIPTION, hasItems(parentDescription1, parentDescription2, parentDescription3));

    }

    @Test
    public void shouldReturnExpectedListForOneorMoreMatchingChildNodes() {
        getParentNodesforOneorMoreMatchingChildNodes(LEVEL_8, LEVEL_7);
        getParentNodesforOneorMoreMatchingChildNodes(LEVEL_7, LEVEL_6);
        getParentNodesforOneorMoreMatchingChildNodes(LEVEL_6, LEVEL_5);
        getParentNodesforOneorMoreMatchingChildNodes(LEVEL_5, LEVEL_4);
        getParentNodesforOneorMoreMatchingChildNodes(LEVEL_4, LEVEL_3);
        getParentNodesforOneorMoreMatchingChildNodes(LEVEL_3, LEVEL_2);
        getParentNodesforOneorMoreMatchingChildNodes(LEVEL_2, LEVEL_1);
    }

    private void getParentNodesforOneorMoreMatchingChildNodes(int nodeLevel, int parentLevel) {
        String nodeLevelCode = getLevelCode(nodeLevel);
        String nodeValue1 = getDefaultValue(nodeLevel, 0);
        String nodeDescription1 = getDefaultDescription(nodeLevel, 0);
        String nodeValue2 = getDefaultValue(nodeLevel, 1);
        String nodeDescription2 = getDefaultDescription(nodeLevel, 1);
        String parentLevelCode = getLevelCode(parentLevel);
        String parentValue1 = getDefaultValue(parentLevel, 0);
        String parentDescription1 = getDefaultDescription(parentLevel, 0);
        String parentValue2 = getDefaultValue(parentLevel, 1);
        String parentDescription2 = getDefaultDescription(parentLevel, 1);

        given()
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_PARENT_NODE_LEVEL, parentLevelCode)
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(NOT_EXISTING_NODE_VALUE, nodeValue1 , nodeValue2))
        .when()
                .post(getParentAtLevelForMultipleChildNodesPath())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_FOR_MULTIPLE_CHILD_NODES_JSON))
                .body(VALUE, hasItems(nodeValue1, nodeValue2))
                .body(LEVEL, hasItem(nodeLevelCode))
                .body(DESCRIPTION, hasItems(nodeDescription1, nodeDescription2))
                .body(PARENT_VALUE, hasItems(parentValue1, parentValue2))
                .body(PARENT_LEVEL, hasItem(parentLevelCode))
                .body(PARENT_DESCRIPTION, hasItems(parentDescription1, parentDescription2));

    }

    @Test
    public void shouldReturnEmptyListIfNoParentFoundForChildNodes() {
        getParentNodesForNotMatchingChildNodes(LEVEL_8, LEVEL_7);
        getParentNodesForNotMatchingChildNodes(LEVEL_7, LEVEL_6);
        getParentNodesForNotMatchingChildNodes(LEVEL_6, LEVEL_5);
        getParentNodesForNotMatchingChildNodes(LEVEL_5, LEVEL_4);
        getParentNodesForNotMatchingChildNodes(LEVEL_4, LEVEL_3);
        getParentNodesForNotMatchingChildNodes(LEVEL_3, LEVEL_2);
        getParentNodesForNotMatchingChildNodes(LEVEL_2, LEVEL_1);
    }

    private void getParentNodesForNotMatchingChildNodes(int nodeLevel, int parentLevel) {
        String nodeLevelCode = getLevelCode(nodeLevel);
        String parentLevelCode = getLevelCode(parentLevel);


        given()
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_PARENT_NODE_LEVEL, parentLevelCode)
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(NOT_EXISTING_NODE_VALUE, NOT_EXISTING_NODE_VALUE1))
        .when()
                .post(getParentAtLevelForMultipleChildNodesPath())
        .then()
                .statusCode(200)
                .body("$", Matchers.hasSize(0));

    }

    @Test
    public void shouldGetAnyParentForBaseAndNonBaseLevel7Nodes() {
        rebuildTestFixtureForNonBaseLeaf();

        getParentForBaseAndNonBaseChildNodes(LEVEL_7, LEVEL_1);
        getParentForBaseAndNonBaseChildNodes(LEVEL_7, LEVEL_2);
        getParentForBaseAndNonBaseChildNodes(LEVEL_7, LEVEL_3);
        getParentForBaseAndNonBaseChildNodes(LEVEL_7, LEVEL_4);
        getParentForBaseAndNonBaseChildNodes(LEVEL_7, LEVEL_5);
        getParentForBaseAndNonBaseChildNodes(LEVEL_7, LEVEL_6);
    }

    private void getParentForBaseAndNonBaseChildNodes(int nodeLevel, int parentLevel) {
        String nodeLevelCode = getLevelCode(nodeLevel);
        String nodeValue1 = getDefaultValueNonBaseLeaf(nodeLevel, 0);
        String nodeDescription1 = getDefaultDescriptionNonBaseLeaf(nodeLevel, 0);
        String nodeValue2 = getDefaultValue(nodeLevel, 1);
        String nodeDescription2 = getDefaultDescription(nodeLevel, 1);
        String nodeValue3 = getDefaultValue(nodeLevel, 2);
        String nodeDescription3 = getDefaultDescription(nodeLevel, 2);

        String parentLevelCode = getLevelCode(parentLevel);
        String parentValue1 = getDefaultValueNonBaseLeaf(parentLevel, 0);
        String parentDescription1 = getDefaultDescriptionNonBaseLeaf(parentLevel, 0);
        String parentValue2 = getDefaultValue(parentLevel, 1);
        String parentDescription2 = getDefaultDescription(parentLevel, 1);
        String parentValue3 = getDefaultValue(parentLevel, 2);
        String parentDescription3 = getDefaultDescription(parentLevel, 2);

        given()
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_PARENT_NODE_LEVEL, parentLevelCode)
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(nodeValue1, nodeValue2, nodeValue3))
                .when()
                .post(getParentAtLevelForMultipleChildNodesPath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_FOR_MULTIPLE_CHILD_NODES_JSON))
                .body(VALUE, hasItems(nodeValue1, nodeValue2, nodeValue3))
                .body(LEVEL, hasItem(nodeLevelCode))
                .body(DESCRIPTION, hasItems(nodeDescription1, nodeDescription2, nodeDescription3))
                .body(PARENT_VALUE, hasItems(parentValue1, parentValue2, parentValue3 ))
                .body(PARENT_LEVEL, hasItem(parentLevelCode))
                .body(PARENT_DESCRIPTION, hasItems(parentDescription1, parentDescription2, parentDescription3));

    }

    @Test
    public void shouldGetAnyParentForLevel7LeafNode() {
        rebuildTestFixtureForNonBaseLeaf();

        getParentForNonBaseLeafNode(LEVEL_7, LEVEL_1);
        getParentForNonBaseLeafNode(LEVEL_7, LEVEL_2);
        getParentForNonBaseLeafNode(LEVEL_7, LEVEL_3);
        getParentForNonBaseLeafNode(LEVEL_7, LEVEL_4);
        getParentForNonBaseLeafNode(LEVEL_7, LEVEL_5);
        getParentForNonBaseLeafNode(LEVEL_7, LEVEL_6);
    }

    private void getParentForNonBaseLeafNode(int nodeLevel, int parentLevel) {
        String nodeValue = getDefaultValueNonBaseLeaf(nodeLevel);
        String nodeLevelCode = getLevelCode(nodeLevel);
        String nodeDescription = getDefaultDescriptionNonBaseLeaf(nodeLevel);

        String parentValue = getDefaultValueNonBaseLeaf(parentLevel);
        String parentLevelCode = getLevelCode(parentLevel);
        String parentDescription = getDefaultDescriptionNonBaseLeaf(parentLevel);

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
                .body(VALUE, is(nodeValue))
                .body(LEVEL, is(nodeLevelCode))
                .body(DESCRIPTION, is(nodeDescription))
                .body(PARENT_VALUE, is(parentValue))
                .body(PARENT_LEVEL, is(parentLevelCode))
                .body(PARENT_DESCRIPTION, is(parentDescription));
    }

    private void buildTestFixture() {
        testNodes = ProductHierarchyTreeFactory.buildFullTree(TEST_TREE_BREADTH);
        defaultNodes = buildDefaultNodes();
        int defaultIndex = randomIndex(defaultNodes);
        defaultNode = defaultNodes.get(defaultIndex);

        productHierarchyRepository.save(testNodes);
    }

    private void rebuildTestFixtureForNonBaseLeaf() {
        testNodes = ProductHierarchyTreeFactory.buildFullTreeWithNonBaseLeafNodes(TEST_TREE_BREADTH);
        defaultNodes = buildDefaultNodesWithNonBaseLeaf();
        defaultNode = defaultNodes.get(0);

        productHierarchyRepository.save(testNodes);
    }

    private List<ProductHierarchyNode> buildDefaultNodes() {
        defaultNodes = new ArrayList<>();
        for (int i = 0 ; i <= TEST_DEFAULT_NODE_SIZE ; ) {
            int defaultIndex = randomIndex(testNodes);
            if (isBaseLevel(Integer.parseInt(testNodes.get(defaultIndex).getLevel()))) {
                defaultNodes.add(testNodes.get(defaultIndex));
                i++;
            }
        }
        return defaultNodes;
    }

    private List<ProductHierarchyNode> buildDefaultNodesWithNonBaseLeaf() {
        defaultNodes = new ArrayList<>();
        int leafNodeIndex = 126;
        for (int i = 0; i <= TEST_DEFAULT_NODE_SIZE; ) {
            defaultNodes.add(testNodes.get(leafNodeIndex++));
            i++;
        }
        return defaultNodes;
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

        testNodes = removeParentNodesAtLevel(testNodes, missingLevel);
        defaultNodes = buildDefaultNodes();
        int defaultIndex = randomIndex(defaultNodes);
        defaultNode = defaultNodes.get(defaultIndex);
        productHierarchyRepository.save(testNodes);
    }

    private String getParentAtLevelPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + GET_PARENT_AT_LEVEL_PATH;
    }

    private String getParentAtLevelForMultipleChildNodesPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + GET_PARENT_AT_LEVEL_MULTIPLE_CHILD_NODES_PATH;
    }

    private boolean isBaseLevel(int level) {
        return level == LEVEL_8;
    }

    private boolean isNonBaseLeafLevel(int level) {
        return level == LEVEL_7;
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

    private String getDefaultValue(int level, int index) {
        if (isBaseLevel(level)) {
            return defaultNodes.get(index).getValue();
        } else {
            return defaultNodes.get(index).getParents().get(parentIndex(level)).getValue();
        }
    }

    private String getDefaultValueNonBaseLeaf(int level) {
        if (isNonBaseLeafLevel(level)) {
            return defaultNode.getValue();
        } else {
            return defaultNode.getParents().get(parentIndex(level + 1)).getValue();
        }
    }

    private String getDefaultValueNonBaseLeaf(int level, int index) {
        if (isNonBaseLeafLevel(level)) {
            return defaultNodes.get(index).getValue();
        } else {
            return defaultNodes.get(index).getParents().get(parentIndex(level + 1)).getValue();
        }
    }

    private String getDefaultDescription(int level) {
        if (isBaseLevel(level)) {
            return defaultNode.getDescription();
        } else {
            return defaultNode.getParents().get(parentIndex(level)).getDescription();
        }
    }

    private String getDefaultDescription(int level, int index) {
        if (isBaseLevel(level)) {
            return defaultNodes.get(index).getDescription();
        } else {
            return defaultNodes.get(index).getParents().get(parentIndex(level)).getDescription();
        }
    }

    private String getDefaultDescriptionNonBaseLeaf(int level) {
        if (isNonBaseLeafLevel(level)) {
            return defaultNode.getDescription();
        } else {
            return defaultNode.getParents().get(parentIndex(level + 1)).getDescription();
        }
    }

    private String getDefaultDescriptionNonBaseLeaf(int level, int index) {
        if (isNonBaseLeafLevel(level)) {
            return defaultNodes.get(index).getDescription();
        } else {
            return defaultNodes.get(index).getParents().get(parentIndex(level + 1)).getDescription();
        }
    }

    private String getLevelCode(int level) {
        return HIERARCHY_LEVELS[level - 1].getCode();
    }

    private int getLevelValueAsInt(String level) {
        return Integer.parseInt(level);
    }

    private List<ProductHierarchyNode> removeParentNodesAtLevel(List<ProductHierarchyNode> phNodes, int levelToDelete) {
        List<ProductHierarchyNode> nodesParentNodesAtLevelRemoved = phNodes.stream().filter(tn -> Integer.parseInt(tn.getLevel()) != levelToDelete).collect(Collectors.toList());
        int index;
        for (ProductHierarchyNode nodeParentNodesAtLevelRemoved : nodesParentNodesAtLevelRemoved) {
            if (getLevelValueAsInt(nodeParentNodesAtLevelRemoved.getLevel()) > levelToDelete) {
                index = 0;
                for (NodeData node : nodeParentNodesAtLevelRemoved.getParents()) {
                    if (getLevelValueAsInt(node.getLevel()) == levelToDelete) {
                        nodeParentNodesAtLevelRemoved.getParents().remove(index);
                        break;
                    }
                    index++;
                }
            }
        }
        return nodesParentNodesAtLevelRemoved;
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        validationResults.forEach(validationResult -> System.out.println(validationResult));
        assertTrue(validationResults.isEmpty());
    }
}
