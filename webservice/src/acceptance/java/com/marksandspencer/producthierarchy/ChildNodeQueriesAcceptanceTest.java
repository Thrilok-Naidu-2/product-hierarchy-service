package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.SecurityConfig;
import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyTreeFactory;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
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
import static io.restassured.RestAssured.withArgs;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ChildNodeQueriesAcceptanceTest {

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

    private static final String PARAM_PAGE_NO = "page";

    private static final String PARAM_PAGE_SIZE = "size";

    private static final int FIRST_PAGE = 0;

    private static final String PARAM_NODE_LEVEL = "nodeLevel";

    private static final String PARAM_NODE_VALUE = "nodeValue";

    private static final String PARAM_CHILDREN_NODE_LEVEL = "childrenNodeLevel";

    private static final String GET_CHILDREN_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/children/levels/{" + PARAM_CHILDREN_NODE_LEVEL + "}";

    private static final String GET_CHILD_NODES_SCHEMA_JSON = "contract/raml/get-child-nodes.schema.json";

    private static final String ERROR_SCHEMA_JSON = "contract/raml/common-error-response.schema.json";

    private static final String NOT_EXISTING_DEPARTMENT_VALUE = "mfsTestNotExistingDepartmentValue";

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

    private int numOfTestNodes;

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
        String nodeLevelCode = getLevelCode(nodeLevel);
        String nodeDescription = getDefaultDescription(nodeLevel);

        String childrenLevelCode = getLevelCode(childrenLevel);

        int numOfChildren = getNumOfChildren(nodeLevel, childrenLevel);

        int pageSize = numOfChildren + 1;

        if (DEBUG) {
            System.out.println("nodeValue: " + nodeValue);
            System.out.println("nodeLevelCode: " + nodeLevelCode);
            System.out.println("nodeDescription: " + nodeDescription);
            System.out.println("childrenLevelCode: " + childrenLevelCode);
            System.out.println("numOfChildren: " + numOfChildren);
            System.out.println("pageSize: " + pageSize);
        }

        ValidatableResponse responseWithChildren = given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, nodeValue)
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_CHILDREN_NODE_LEVEL, childrenLevelCode)
                .queryParam(PARAM_PAGE_SIZE, pageSize)
                .queryParam(PARAM_PAGE_NO, FIRST_PAGE)
                .when()
                .get(getChildrenAtLevelPath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_CHILD_NODES_SCHEMA_JSON))
                .body("value", is(nodeValue))
                .body("level", is(nodeLevelCode))
                .body("description", is(nodeDescription));

        ValidatableResponse childrenRoot = responseWithChildren.root("children.content");

        childrenRoot.body("size()", is(numOfChildren));

        for (int index = 0; index < numOfChildren; index++) {
            childrenRoot.body("[%d].value", withArgs(index), startsWith(nodeValue)); //This is true only with the current test data set
            childrenRoot.body("[%d].description", withArgs(index), startsWith(nodeDescription)); //This is true only with the current test data set
            childrenRoot.body("[%d].level", withArgs(index), is(childrenLevelCode));
        }
    }

    @Test
    public void shouldGetChildrenPaginated() {
        getChildrenForNodeAndAssertThatPaginated(LEVEL_7, LEVEL_8, PageType.FIRST);
        getChildrenForNodeAndAssertThatPaginated(LEVEL_7, LEVEL_8, PageType.OUT);

        getChildrenForNodeAndAssertThatPaginated(LEVEL_6, LEVEL_8, PageType.FIRST);
        getChildrenForNodeAndAssertThatPaginated(LEVEL_6, LEVEL_8, PageType.OUT);

        getChildrenForNodeAndAssertThatPaginated(LEVEL_5, LEVEL_7, PageType.FIRST);
        getChildrenForNodeAndAssertThatPaginated(LEVEL_5, LEVEL_7, PageType.OUT);

        getChildrenForNodeAndAssertThatPaginated(LEVEL_4, LEVEL_6, PageType.FIRST);
        getChildrenForNodeAndAssertThatPaginated(LEVEL_4, LEVEL_6, PageType.OUT);

        getChildrenForNodeAndAssertThatPaginated(LEVEL_3, LEVEL_5, PageType.FIRST);
        getChildrenForNodeAndAssertThatPaginated(LEVEL_3, LEVEL_5, PageType.OUT);

        getChildrenForNodeAndAssertThatPaginated(LEVEL_2, LEVEL_4, PageType.FIRST);
        getChildrenForNodeAndAssertThatPaginated(LEVEL_2, LEVEL_4, PageType.OUT);

        getChildrenForNodeAndAssertThatPaginated(LEVEL_1, LEVEL_3, PageType.FIRST);
        getChildrenForNodeAndAssertThatPaginated(LEVEL_1, LEVEL_3, PageType.OUT);
    }

    private void getChildrenForNodeAndAssertThatPaginated(int nodeLevel, int childrenLevel, PageType pageType) {
        String nodeValue = getDefaultValue(nodeLevel);
        String nodeLevelCode = getLevelCode(nodeLevel);
        String nodeDescription = getDefaultDescription(nodeLevel);

        String childrenLevelCode = getLevelCode(childrenLevel);

        int numOfChildren = getNumOfChildren(nodeLevel, childrenLevel);

        int pageSize = numOfChildren - 1;

        int pageNumber = -1;
        int expectedContentSize = -1;
        boolean isFirst = false;
        boolean isLast = false;

        if (pageType == PageType.FIRST) {
            pageNumber = FIRST_PAGE;
            expectedContentSize = pageSize;
            isFirst = true;
            isLast = false;
        } else if (pageType == PageType.OUT) {
            pageNumber = (numOfChildren / pageSize) + 2;
            expectedContentSize = 0;
            isFirst = false;
            isLast = true;
        }

        if (DEBUG) {
            System.out.println("nodeValue: " + nodeValue);
            System.out.println("nodeLevelCode: " + nodeLevelCode);
            System.out.println("nodeDescription: " + nodeDescription);
            System.out.println("childrenLevelCode: " + childrenLevelCode);
            System.out.println("numOfChildren: " + numOfChildren);
            System.out.println("pageSize: " + pageSize);
        }

        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, nodeValue)
                .pathParam(PARAM_NODE_LEVEL, nodeLevelCode)
                .pathParam(PARAM_CHILDREN_NODE_LEVEL, childrenLevelCode)
                .queryParam(PARAM_PAGE_SIZE, pageSize)
                .queryParam(PARAM_PAGE_NO, pageNumber)
        .when()
                .get(getChildrenAtLevelPath())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_CHILD_NODES_SCHEMA_JSON))
                .body("value", is(nodeValue))
                .body("level", is(nodeLevelCode))
                .body("description", is(nodeDescription))
                .root("children")
                .body("content.size()", is(expectedContentSize))
                .body("totalElements", is(numOfChildren))
                .body("number", is(pageNumber))
                .body("size", is(pageSize))
                .body("totalPages", is(roundUp(numOfChildren, pageSize)))
                .body("numberOfElements", is(expectedContentSize))
                .body("first", is(isFirst))
                .body("last", is(isLast));
    }

    private enum PageType {
        FIRST, OUT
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

    private void buildTestFixture() {
        testNodes = ProductHierarchyTreeFactory.buildFullTree(TEST_TREE_BREADTH);
        numOfTestNodes = testNodes.size();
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

    private String getChildrenAtLevelPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + GET_CHILDREN_AT_LEVEL_PATH;
    }

    private int roundUp(final int num, final int divisor) {
        return (num + divisor - 1) / divisor;
    }

    private int getNumOfChildren(int nodeLevel, int childrenLevel) {
        return Double.valueOf(Math.pow(TEST_TREE_BREADTH, childrenLevel - nodeLevel)).intValue();
    }

}
