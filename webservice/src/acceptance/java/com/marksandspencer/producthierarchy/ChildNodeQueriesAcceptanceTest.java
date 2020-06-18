package com.marksandspencer.producthierarchy;

import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyTreeFactory;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.withArgs;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class ChildNodeQueriesAcceptanceTest {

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

    private static final int NON_BASE_LEAF_NODE_START_INDEX_FOR_TREE_BREADTH_2 = 126;

    private static final String PARAM_PAGE_NO = "page";

    private static final String PARAM_PAGE_SIZE = "size";

    private static final int FIRST_PAGE = 0;

    private static final String PARAM_NODE_LEVEL = "nodeLevel";

    private static final String PARAM_NODE_VALUE = "nodeValue";

    private static final String PARAM_CHILDREN_NODE_LEVEL = "childrenNodeLevel";

    private static final String GET_CHILDREN_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/children/levels/{" + PARAM_CHILDREN_NODE_LEVEL + "}";

    private static final String GET_CHILD_NODES_SCHEMA_JSON = "contract/raml/responses/get-child-nodes.schema.json";

    private static final String ERROR_SCHEMA_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final String NOT_EXISTING_DEPARTMENT_VALUE = "mfsTestNotExistingDepartmentValue";

    private static final String NON_BASE_LEAF_NODE = "ID_1_2_2_2_2_2_2";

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

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @BeforeEach
    public void setup() {
        assertEquals(NUM_OF_LEVELS, HIERARCHY_LEVELS.length);

        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

        buildTestFixture();
    }

    @AfterEach
    public void tearDown() {
        deleteTestFixture();
    }

    @Test
    public void shouldGetAnyLevelChildrenForLevel7Node() {
        getChildrenForNodeAndAssertValues(LEVEL_7, LEVEL_8);
    }

    @Test
    public void shouldGetAnyLevelChildrenForLevel6Node() {
        getChildrenForNodeAndAssertValues(LEVEL_6, LEVEL_7);
        getChildrenForNodeAndAssertValues(LEVEL_6, LEVEL_8);
    }

    @Test
    public void shouldGetAnyLevelChildrenForLevel5Node() {
        getChildrenForNodeAndAssertValues(LEVEL_5, LEVEL_6);
        getChildrenForNodeAndAssertValues(LEVEL_5, LEVEL_7);
        getChildrenForNodeAndAssertValues(LEVEL_5, LEVEL_8);
    }

    @Test
    public void shouldGetAnyLevelChildrenForLevel4Node() {
        getChildrenForNodeAndAssertValues(LEVEL_4, LEVEL_5);
        getChildrenForNodeAndAssertValues(LEVEL_4, LEVEL_6);
        getChildrenForNodeAndAssertValues(LEVEL_4, LEVEL_7);
        getChildrenForNodeAndAssertValues(LEVEL_4, LEVEL_8);
    }

    @Test
    public void shouldGetAnyLevelChildrenForLevel3Node() {
        getChildrenForNodeAndAssertValues(LEVEL_3, LEVEL_4);
        getChildrenForNodeAndAssertValues(LEVEL_3, LEVEL_5);
        getChildrenForNodeAndAssertValues(LEVEL_3, LEVEL_6);
        getChildrenForNodeAndAssertValues(LEVEL_3, LEVEL_7);
        getChildrenForNodeAndAssertValues(LEVEL_3, LEVEL_8);
    }

    @Test
    public void shouldGetAnyLevelChildrenForLevel2Node() {
        getChildrenForNodeAndAssertValues(LEVEL_2, LEVEL_3);
        getChildrenForNodeAndAssertValues(LEVEL_2, LEVEL_4);
        getChildrenForNodeAndAssertValues(LEVEL_2, LEVEL_5);
        getChildrenForNodeAndAssertValues(LEVEL_2, LEVEL_6);
        getChildrenForNodeAndAssertValues(LEVEL_2, LEVEL_7);
        getChildrenForNodeAndAssertValues(LEVEL_2, LEVEL_8);
    }

    @Test
    public void shouldGetAnyLevelChildrenForLevel1Node() {
        getChildrenForNodeAndAssertValues(LEVEL_1, LEVEL_2);
        getChildrenForNodeAndAssertValues(LEVEL_1, LEVEL_3);
        getChildrenForNodeAndAssertValues(LEVEL_1, LEVEL_4);
        getChildrenForNodeAndAssertValues(LEVEL_1, LEVEL_5);
        getChildrenForNodeAndAssertValues(LEVEL_1, LEVEL_6);
        getChildrenForNodeAndAssertValues(LEVEL_1, LEVEL_7);
        getChildrenForNodeAndAssertValues(LEVEL_1, LEVEL_8);
    }

    private void getChildrenForNodeAndAssertValues(int nodeLevel, int childrenLevel) {
        String nodeValue = getDefaultValue(nodeLevel);
        String nodeDescription = getDefaultDescription(nodeLevel);

        getChildrenAndAssertValues(nodeLevel, childrenLevel, nodeValue, nodeDescription);
    }

    @Test
    public void shouldGetNonBaseLeafChildNodeFromAllParentLevels() {
        rebuildTestFixtureForNonBaseLeaf();
        getChildrenWithNonBaseLeafForNodeAndAssertValues(LEVEL_1, LEVEL_7);
        getChildrenWithNonBaseLeafForNodeAndAssertValues(LEVEL_2, LEVEL_7);
        getChildrenWithNonBaseLeafForNodeAndAssertValues(LEVEL_3, LEVEL_7);
        getChildrenWithNonBaseLeafForNodeAndAssertValues(LEVEL_4, LEVEL_7);
        getChildrenWithNonBaseLeafForNodeAndAssertValues(LEVEL_5, LEVEL_7);
        getChildrenWithNonBaseLeafForNodeAndAssertValues(LEVEL_6, LEVEL_7);
    }

    private void getChildrenWithNonBaseLeafForNodeAndAssertValues(int nodeLevel, int childrenLevel) {
        String nodeValue = getDefaultNodeParentValue(nodeLevel);
        String nodeDescription = getDefaultNodeParentDescription(nodeLevel);

        getChildrenAndAssertValues(nodeLevel, childrenLevel, nodeValue, nodeDescription);
    }

    private void getChildrenAndAssertValues(int nodeLevel, int childrenLevel, String nodeValue, String nodeDescription) {

        String nodeLevelCode = getLevelCode(nodeLevel);
        String childrenLevelCode = getLevelCode(childrenLevel);

        int numOfChildren = getNumOfChildren(nodeLevel, childrenLevel);

        int pageSize = numOfChildren + 1;

        ValidatableResponse responseWithChildren = getChildrenResponseAssertSuccess(nodeValue, nodeLevelCode, nodeDescription, childrenLevelCode, pageSize, FIRST_PAGE);

        ValidatableResponse childrenRoot = responseWithChildren.root("children.content");

        childrenRoot.body("size()", is(numOfChildren));

        for (int index = 0; index < numOfChildren; index++) {
            childrenRoot.body("[%d].value", withArgs(index), startsWith(nodeValue)); //This is true only with the current test data set
            childrenRoot.body("[%d].description", withArgs(index), startsWith(nodeDescription)); //This is true only with the current test data set
            childrenRoot.body("[%d].level", withArgs(index), is(childrenLevelCode));
        }
    }

    @Test
    public void shouldGetChildrenPaginated_firstPage() {
        getChildrenForNodeAndAssertThatFirstPage(LEVEL_7, LEVEL_8);
        getChildrenForNodeAndAssertThatFirstPage(LEVEL_6, LEVEL_8);
        getChildrenForNodeAndAssertThatFirstPage(LEVEL_5, LEVEL_7);
        getChildrenForNodeAndAssertThatFirstPage(LEVEL_4, LEVEL_6);
        getChildrenForNodeAndAssertThatFirstPage(LEVEL_3, LEVEL_5);
        getChildrenForNodeAndAssertThatFirstPage(LEVEL_2, LEVEL_4);
        getChildrenForNodeAndAssertThatFirstPage(LEVEL_1, LEVEL_3);
    }

    @Test
    public void shouldGetChildrenPaginated_lastPage() {
        getChildrenForNodeAndAssertThatLastPage(LEVEL_7, LEVEL_8);
        getChildrenForNodeAndAssertThatLastPage(LEVEL_6, LEVEL_8);
        getChildrenForNodeAndAssertThatLastPage(LEVEL_5, LEVEL_7);
        getChildrenForNodeAndAssertThatLastPage(LEVEL_4, LEVEL_6);
        getChildrenForNodeAndAssertThatLastPage(LEVEL_3, LEVEL_5);
        getChildrenForNodeAndAssertThatLastPage(LEVEL_2, LEVEL_4);
        getChildrenForNodeAndAssertThatLastPage(LEVEL_1, LEVEL_3);
    }

    @Test
    public void shouldGetChildrenPaginated_afterLastPage() {
        getChildrenForNodeAndAssertThatPageAfterLastPage(LEVEL_7, LEVEL_8);
        getChildrenForNodeAndAssertThatPageAfterLastPage(LEVEL_6, LEVEL_8);
        getChildrenForNodeAndAssertThatPageAfterLastPage(LEVEL_5, LEVEL_7);
        getChildrenForNodeAndAssertThatPageAfterLastPage(LEVEL_4, LEVEL_6);
        getChildrenForNodeAndAssertThatPageAfterLastPage(LEVEL_3, LEVEL_5);
        getChildrenForNodeAndAssertThatPageAfterLastPage(LEVEL_2, LEVEL_4);
        getChildrenForNodeAndAssertThatPageAfterLastPage(LEVEL_1, LEVEL_3);
    }

    private void getChildrenForNodeAndAssertThatFirstPage(int nodeLevel, int childrenLevel) {

        int numOfChildren = getNumOfChildren(nodeLevel, childrenLevel);
        int pageSize = numOfChildren - 1;
        int pageNumber = FIRST_PAGE;
        int expectedContentSize = pageSize;
        boolean isFirst = true;
        boolean isLast = false;
        getChildrenForNodeAndAssertPagination(nodeLevel, childrenLevel, pageSize, pageNumber, expectedContentSize, numOfChildren, isFirst, isLast);
    }

    private void getChildrenForNodeAndAssertThatLastPage(int nodeLevel, int childrenLevel) {

        int numOfChildren = getNumOfChildren(nodeLevel, childrenLevel);
        int pageSize = numOfChildren - 1;
        int pageNumber = 1;
        int expectedContentSize = 1;
        boolean isFirst = false;
        boolean isLast = true;

        getChildrenForNodeAndAssertPagination(nodeLevel, childrenLevel, pageSize, pageNumber, expectedContentSize, numOfChildren, isFirst, isLast);
    }

    private void getChildrenForNodeAndAssertThatPageAfterLastPage(int nodeLevel, int childrenLevel) {

        int numOfChildren = getNumOfChildren(nodeLevel, childrenLevel);
        int pageSize = numOfChildren - 1;
        int pageNumber = (numOfChildren / pageSize) + 2;
        int expectedContentSize = 0;
        boolean isFirst = false;
        boolean isLast = true;

        getChildrenForNodeAndAssertPagination(nodeLevel, childrenLevel, pageSize, pageNumber, expectedContentSize, numOfChildren, isFirst, isLast);
    }

    private void getChildrenForNodeAndAssertPagination(int nodeLevel, int childrenLevel, int pageSize, int pageNumber, int expectedContentSize, int numOfChildren, boolean isFirst, boolean isLast) {
        ValidatableResponse response = getChildrenResponseAssertSuccess(nodeLevel, childrenLevel, pageSize, pageNumber);

        response.root("children")
                .body("content.size()", is(expectedContentSize))
                .body("totalElements", is(numOfChildren))
                .body("number", is(pageNumber))
                .body("size", is(pageSize))
                .body("totalPages", is(roundUp(numOfChildren, pageSize)))
                .body("numberOfElements", is(expectedContentSize))
                .body("first", is(isFirst))
                .body("last", is(isLast));
    }

    /**
     * Note: This test is added to ensure that the custom pagination solution, added for non-default node queries only, is working as expected.
     * (If the solution is changed in the future that way that the pagination is provided by the framework, this test can be removed. )
     */
    @Test
    public void shouldPaginationBeCompleteAndConsistentForNonDefaultNodes() {
        int nodeLevel = 1;
        int notBaseNodeChildrenLevel = 7; //This cannot be base node level (= 8 at the time of writing of the test)
        int numOfChildren = getNumOfChildren(nodeLevel, notBaseNodeChildrenLevel);
        int numberOfPages = 10;
        int pageSize = roundUp(numOfChildren, numberOfPages);

        Set<String> allChildren = new HashSet<>(numOfChildren);

        for (int page = 0; page < numberOfPages; page++) {
            Collection<String> children = getChildrenByQuery(nodeLevel, notBaseNodeChildrenLevel, pageSize, page);
            allChildren.addAll(children);
        }

        assertEquals(numOfChildren, allChildren.size());
    }

    private Collection<String> getChildrenByQuery(int nodeLevel, int childrenLevel, int pageSize, int page) {

        ValidatableResponse response = getChildrenResponseAssertSuccess(nodeLevel, childrenLevel, pageSize, page);

        Collection<String> children = response.extract().path("children.content");

        return children;
    }

    @Test
    public void shouldReturn404IfParentNodeDoesNotExist() {
        get404IfParentNodeDoesNotExist(LEVEL_7, LEVEL_8);
        get404IfParentNodeDoesNotExist(LEVEL_6, LEVEL_8);
        get404IfParentNodeDoesNotExist(LEVEL_5, LEVEL_7);
        get404IfParentNodeDoesNotExist(LEVEL_4, LEVEL_6);
        get404IfParentNodeDoesNotExist(LEVEL_3, LEVEL_5);
        get404IfParentNodeDoesNotExist(LEVEL_2, LEVEL_4);
        get404IfParentNodeDoesNotExist(LEVEL_1, LEVEL_3);
    }

    private void get404IfParentNodeDoesNotExist(int nodeLevel, int childrenLevel) {
        String nodeValue = NOT_EXISTING_DEPARTMENT_VALUE;
        String nodeLevelCode = getLevelCode(nodeLevel);
        String childrenLevelCode = getLevelCode(childrenLevel);

        sendQueryAssert404(nodeValue, nodeLevelCode, childrenLevelCode);
    }

    @Test
    public void shouldReturn404ForChildNodeQueryOnNonBaseLeafNode() {
        rebuildTestFixtureForNonBaseLeaf();
        getChildrenForNonBaseLeafNodeAndAssert404();
    }

    private void buildTestFixture() {
        testNodes = ProductHierarchyTreeFactory.buildFullTree(TEST_TREE_BREADTH);
        defaultNode = buildDefaultNode();

        productHierarchyRepository.saveAll(testNodes);
    }

    private void rebuildTestFixtureForNonBaseLeaf() {

        // The parent of the last(rightmost) level8 node is made the non-base leaf, hence its index is 126 for tree of breadth 2
        assert (TEST_TREE_BREADTH == 2);
        assert (NON_BASE_LEAF_NODE_START_INDEX_FOR_TREE_BREADTH_2 == 126);

        deleteTestFixture();

        testNodes = ProductHierarchyTreeFactory.buildFullTreeWithNonBaseLeafNodes(TEST_TREE_BREADTH);
        defaultNode = buildDefaultNonBaseLeafNode();

        productHierarchyRepository.saveAll(testNodes);
    }

    private ProductHierarchyNode buildDefaultNode() {

        int defaultIndex;
        do {
            defaultIndex = randomIndex(testNodes);
            defaultNode = null;
            if (isBaseLevel(Integer.parseInt(testNodes.get(defaultIndex).getLevel()))) {
                defaultNode = testNodes.get(defaultIndex);
            }
        } while (defaultNode == null);
        return defaultNode;
    }

    private ProductHierarchyNode buildDefaultNonBaseLeafNode() {

        int leafNodeIndex = NON_BASE_LEAF_NODE_START_INDEX_FOR_TREE_BREADTH_2;

        defaultNode = testNodes.get(leafNodeIndex);

        return defaultNode;
    }

    private int randomIndex(List<ProductHierarchyNode> testNodes) {
        return ThreadLocalRandom.current().nextInt(0, testNodes.size()); //Just an extra bit, not essential. Just to be sure the tests don't return false positives for some fixed values
    }

    private void deleteTestFixture() {
        productHierarchyRepository.deleteAll(testNodes);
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

    private String getDefaultNodeParentValue(int level) {
        return defaultNode.getParents().get(parentIndex(level + 1)).getValue();
    }

    private String getDefaultNodeParentDescription(int level) {
        return defaultNode.getParents().get(parentIndex(level + 1)).getDescription();
    }

    private String getLevelCode(int level) {
        return HIERARCHY_LEVELS[level - 1].getCode();
    }

    private String getChildrenAtLevelPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + GET_CHILDREN_AT_LEVEL_PATH;
    }

    private int roundUp(final int num, final int divisor) {
        return (num + divisor - 1) / divisor;
    }

    private int getNumOfChildren(int nodeLevel, int childrenLevel) {
        return Double.valueOf(Math.pow(TEST_TREE_BREADTH, childrenLevel - nodeLevel)).intValue();
    }

    private ValidatableResponse getChildrenResponseAssertSuccess(int nodeLevel, int childrenLevel, int pageSize, int page) {
        String nodeValue = getDefaultValue(nodeLevel);
        String nodeLevelCode = getLevelCode(nodeLevel);
        String nodeDescription = getDefaultDescription(nodeLevel);

        String childrenLevelCode = getLevelCode(childrenLevel);
        return getChildrenResponseAssertSuccess(nodeValue, nodeLevelCode, nodeDescription, childrenLevelCode, pageSize, page);
    }

    private ValidatableResponse getChildrenResponseAssertSuccess(String nodeValue, String nodeLevelCode, String nodeDescription, String childrenLevelCode, int pageSize, int page) {

        ValidatableResponse response = given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, nodeValue)
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_CHILDREN_NODE_LEVEL, childrenLevelCode)
                .queryParam(PARAM_PAGE_SIZE, pageSize)
                .queryParam(PARAM_PAGE_NO, page)
                .when()
                .get(getChildrenAtLevelPath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_CHILD_NODES_SCHEMA_JSON))
                .body("value", is(nodeValue))
                .body("level", is(nodeLevelCode))
                .body("description", is(nodeDescription));

        return response;
    }

    private void sendQueryAssert404(String nodeValue, String nodeLevelCode, String childrenLevelCode) {
        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, nodeValue)
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_CHILDREN_NODE_LEVEL, childrenLevelCode)
                .when()
                .get(getChildrenAtLevelPath())
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));
    }

    private void getChildrenForNonBaseLeafNodeAndAssert404() {
        String nodeLevelCode = getLevelCode(LEVEL_7);
        String childrenLevelCode = getLevelCode(LEVEL_8);
        sendQueryAssert404(NON_BASE_LEAF_NODE, nodeLevelCode, childrenLevelCode);
    }

}