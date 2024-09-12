package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.domain.LanguageDescription;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyFactory;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildPostBodyRequestValues;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.is;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("integrationTest")
@TestPropertySource(properties = {"security.basic.enabled = false"})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DownstreamIntegrationTest {

    private static final String PARAM_NODE_LEVEL = "nodeLevel";

    private static final String PARAM_NODE_VALUE = "nodeValue";

    private static final String PARAM_PARENT_NODE_LEVEL = "parentLevel";

    private static final String PARAM_CHILDREN_NODE_LEVEL = "childrenNodeLevel";

    private static final String GET_PARENT_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/parents/levels/{" + PARAM_PARENT_NODE_LEVEL + "}";

    private static final String GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/parents/levels/{" + PARAM_PARENT_NODE_LEVEL + "}";

    private static final String GET_CHILDREN_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/children/levels/{" + PARAM_CHILDREN_NODE_LEVEL + "}";

    private static final String GET_PARENT_NODE_SCHEMA_JSON = "contract/raml/responses/get-parent-node.schema.json";

    private static final String GET_PARENT_NODE_SCHEMA_FOR_CHILD_NODES_POST_REQUEST_JSON = "contract/raml/responses/get-parent-nodes-multiple-child-nodes.schema.json";

    private static final String GET_CHILD_NODES_SCHEMA_JSON = "contract/raml/responses/get-child-nodes.schema.json";

    private static final String baseUrl = "http://localhost";

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @LocalServerPort
    private int port;

    private ProductHierarchyNode testNode;

    @BeforeEach
    public void setup() {
        buildTestFixture();
    }

    @AfterEach
    public void tearDown() throws Exception {
        deleteTestFixture();
        Thread.sleep(10000);

    }

    @Test
    public void shouldGetParentAtLevelForNode() {
        given()
                .pathParam(PARAM_NODE_VALUE, childValue())
                .pathParam(PARAM_NODE_LEVEL, childLevel())
                .pathParam(PARAM_PARENT_NODE_LEVEL, parentLevel())
                .when()
                .get(getParentAtLevelPath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_JSON))
                .body("value", is(childValue()))
                .body("level", is(childLevel()))
                .body("description", is(childDescription()))
                .body("parent.value", is(parentValue()))
                .body("parent.level", is(parentLevel()))
                .body("parent.description", is(parentDescription()))
                .body("parent.descriptions[0].description", is(parentDescriptions()[0]))
                .body("parent.descriptions[0].language", is(parentDescriptions()[1]));
    }

    @Test
    public void shouldGetParentAtLevelForNodeUsingPostRequest() {
        given()
                .pathParam(PARAM_NODE_LEVEL, childLevel())
                .pathParam(PARAM_PARENT_NODE_LEVEL, parentLevel())
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post((getParentAtLevelPathForPostRequest()))
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_FOR_CHILD_NODES_POST_REQUEST_JSON))
                .body("[0].value", is(childValue()))
                .body("[0].level", is(childLevel()))
                .body("[0].description", is(childDescription()))
                .body("[0].parent.value", is(parentValue()))
                .body("[0].parent.level", is(parentLevel()))
                .body("[0].parent.description", is(parentDescription()))
                .body("[0].parent.descriptions[0].description", is(parentDescriptions()[0]))
                .body("[0].parent.descriptions[0].language", is(parentDescriptions()[1]));
    }

    @Test
    public void shouldGetChildrenAtLevelForNode() {
        given()
                .pathParam(PARAM_NODE_VALUE, parentValue())
                .pathParam(PARAM_NODE_LEVEL, parentLevel())
                .pathParam(PARAM_CHILDREN_NODE_LEVEL, childLevel())
                .when()
                .get(getChildrenAtLevelPath())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_CHILD_NODES_SCHEMA_JSON))
                .body("value", is(parentValue()))
                .body("level", is(parentLevel()))
                .body("description", is(parentDescription()))
                .body("children.content[0].value", is(childValue()))
                .body("children.content[0].level", is(childLevel()))
                .body("children.content[0].description", is(childDescription()))
                .body("children.content[0].descriptions[0].description", is(childDescriptions()[0]))
                .body("children.content[0].descriptions[0].language", is(childDescriptions()[1]));
    }

    private void buildTestFixture() {
        testNode = ProductHierarchyFactory.createDefaultTestItemWithDepartment();
        productHierarchyRepository.save(testNode);
    }

    private void deleteTestFixture() {
        productHierarchyRepository.delete(testNode);
    }

    private String childValue() {
        return testNode.getValue();
    }

    private String childLevel() {
        return testNode.getLevel();
    }

    private String childDescription() {
        return testNode.getDescription();
    }

    private String[] childDescriptions() {
        LanguageDescription en = testNode.getDescriptions().get(0);
        String[] result = {en.getDescription(), en.getLanguage()};
        return result;
    }

    private String parentValue() {
        return testNode.getParents().get(0).getValue();
    }

    private String parentLevel() {
        return testNode.getParents().get(0).getLevel();
    }

    private String parentDescription() {
        return testNode.getParents().get(0).getDescription();
    }

    private String[] parentDescriptions() {
        LanguageDescription en = testNode.getParents().get(0).getDescriptions().get(0);
        String[] result = {en.getDescription(), en.getLanguage()};
        return result;
    }

    private String getParentAtLevelPath() {
        String s = baseUrl + ":" + port + GET_PARENT_AT_LEVEL_PATH;
        return baseUrl + ":" + port + GET_PARENT_AT_LEVEL_PATH;
    }

    private String getParentAtLevelPathForPostRequest() {
        return baseUrl + ":" + port + GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH;
    }

    private String getChildrenAtLevelPath() {
        return baseUrl + ":" + port + GET_CHILDREN_AT_LEVEL_PATH;
    }

}
