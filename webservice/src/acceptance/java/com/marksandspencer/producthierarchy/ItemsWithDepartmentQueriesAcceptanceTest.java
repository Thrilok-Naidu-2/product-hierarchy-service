package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.configuration.ProductHierarchyConfig;
import com.marksandspencer.producthierarchy.configuration.SecurityConfig;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyFactory;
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

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.is;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ItemsWithDepartmentQueriesAcceptanceTest {

    private static final String DEPARTMENT_LEVEL = "05";

    private static final String ITEM_LEVEL = "08";

    private static final String PARAM_PAGE_NO = "page";

    private static final String PARAM_PAGE_SIZE = "size";

    private static final String PARAM_NODE_LEVEL = "nodeLevel";

    private static final String PARAM_NODE_VALUE = "nodeValue";

    private static final String PARAM_PARENT_NODE_LEVEL = "parentLevel";

    private static final String PARAM_CHILDREN_NODE_LEVEL = "childrenNodeLevel";

    private static final String GET_PARENT_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/parents/levels/{" + PARAM_PARENT_NODE_LEVEL + "}";

    private static final String GET_CHILDREN_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/children/levels/{" + PARAM_CHILDREN_NODE_LEVEL + "}";

    private static final String GET_PARENT_NODE_SCHEMA_JSON = "contract/raml/get-parent-node.schema.json";

    private static final String GET_CHILD_NODES_SCHEMA_JSON = "contract/raml/get-child-nodes.schema.json";

    private static final String ERROR_SCHEMA_JSON = "contract/raml/common-error-response.schema.json";

    private static final int NUM_OF_TEST_NODES = 3;

    private static final int DEFAULT_DEPARTMENT_INDEX = 0;

    private static final int CONTROL_DEPARTMENT_INDEX = 1;

    private static final int FIRST_PAGE = 0;

    private static final String NOT_EXISTING_ITEM_VALUE = "mfsTestNotExistingItemValue";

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

//    These are nodes additional to the test nodes, to ensure they do not appear in the queries
    private List<ProductHierarchyNode> controlNodes;

    @Before
    public void setup() {
        final SecurityConfig.User user = securityConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

        buildTestFixture();
    }

    @After
    public void tearDown() {
        deleteTestFixture();
    }

    @Test
    public void shouldGetDepartmentForItem() {
        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, defaultItemValue())
                .pathParam(PARAM_NODE_LEVEL, ITEM_LEVEL)
                .pathParam(PARAM_PARENT_NODE_LEVEL, DEPARTMENT_LEVEL)
        .when()
                .get(getParentAtLevelPath())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_JSON))
                .body("value", is(defaultItemValue()))
                .body("level", is(ITEM_LEVEL))
                .body("description", is(defautItemDescription()))
                .body("parent.value", is(departmentValue()))
                .body("parent.level", is(DEPARTMENT_LEVEL))
                .body("parent.description", is(departmentDescription()));
    }

    @Test
    public void shouldReturn404ForGettingDepartmentIfItemDoesNotExist() {
        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, NOT_EXISTING_ITEM_VALUE)
                .pathParam(PARAM_NODE_LEVEL, ITEM_LEVEL)
                .pathParam(PARAM_PARENT_NODE_LEVEL, DEPARTMENT_LEVEL)
        .when()
                .get(getParentAtLevelPath())
        .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));
    }

    @Test
    public void shouldGetItemsForDepartment() {
        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, departmentValue())
                .pathParam(PARAM_NODE_LEVEL, DEPARTMENT_LEVEL)
                .pathParam(PARAM_CHILDREN_NODE_LEVEL, ITEM_LEVEL)
                .queryParam(PARAM_PAGE_SIZE, NUM_OF_TEST_NODES + 1)
                .queryParam(PARAM_PAGE_NO, FIRST_PAGE)
        .when()
                .get(getChildrenAtLevelPath())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_CHILD_NODES_SCHEMA_JSON))
                .body("value", is(departmentValue()))
                .body("level", is(DEPARTMENT_LEVEL))
                .body("description", is(departmentDescription()))
                .root("children.content")
                .body("size()", is(NUM_OF_TEST_NODES))
                .body("[0].value", is(defaultItemValue()))
                .body("[0].level", is(ITEM_LEVEL))
                .body("[0].description", is(defautItemDescription()));
    }

    @Test
    public void shouldGetPaginatedItemsForDepartment() {

        final int pageSize = NUM_OF_TEST_NODES - 1;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, departmentValue())
                .pathParam(PARAM_NODE_LEVEL, DEPARTMENT_LEVEL)
                .pathParam(PARAM_CHILDREN_NODE_LEVEL, ITEM_LEVEL)
                .queryParam(PARAM_PAGE_SIZE, pageSize)
                .queryParam(PARAM_PAGE_NO, FIRST_PAGE)
        .when()
                .get(getChildrenAtLevelPath())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_CHILD_NODES_SCHEMA_JSON))
                .root("children")
                .body("content.size()", is(pageSize))
                .body("totalElements", is(NUM_OF_TEST_NODES))
                .body("number", is(FIRST_PAGE))
                .body("size", is(pageSize))
                .body("totalPages", is(roundUp(NUM_OF_TEST_NODES, pageSize)))
                .body("numberOfElements", is(pageSize))
                .body("first", is(true))
                .body("last", is(false));
    }

    @Test
    public void shouldReturn404ForGettingItemsIfDepartmentDoesNotExist() {
        given()
                .accept(APPLICATION_JSON_VALUE)
                .pathParam(PARAM_NODE_VALUE, NOT_EXISTING_DEPARTMENT_VALUE)
                .pathParam(PARAM_NODE_LEVEL, DEPARTMENT_LEVEL)
                .pathParam(PARAM_CHILDREN_NODE_LEVEL, ITEM_LEVEL)
        .when()
                .get(getChildrenAtLevelPath())
        .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));
    }

    private void buildTestFixture() {
        long count = productHierarchyRepository.count();
        System.out.println("Number of item before insertion:" + count);

        testNodes = ProductHierarchyFactory.createNumberOfTestItemsForSameDepartment(NUM_OF_TEST_NODES, DEFAULT_DEPARTMENT_INDEX);
        productHierarchyRepository.save(testNodes);

        controlNodes = ProductHierarchyFactory.createNumberOfTestItemsForSameDepartment(NUM_OF_TEST_NODES, CONTROL_DEPARTMENT_INDEX);
        productHierarchyRepository.save(controlNodes);
    }

    private void deleteTestFixture() {
        productHierarchyRepository.delete(testNodes);
        productHierarchyRepository.delete(controlNodes);
    }

    private String getParentAtLevelPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + GET_PARENT_AT_LEVEL_PATH;
    }

    private String getChildrenAtLevelPath() {
        return productHierarchyConfig.getEndpoint() + ":" + port + GET_CHILDREN_AT_LEVEL_PATH;
    }

    private String defaultItemValue() {
        return testNodes.get(0).getValue();
    }

    private String defautItemDescription() {
        return testNodes.get(0).getDescription();
    }

    private String departmentValue() {
        return testNodes.get(0).getParents().get(0).getValue();
    }

    private String departmentDescription() {
        return testNodes.get(0).getParents().get(0).getDescription();
    }

    private int roundUp(final int num, final int divisor) {
        return (num + divisor - 1) / divisor;
    }


}
