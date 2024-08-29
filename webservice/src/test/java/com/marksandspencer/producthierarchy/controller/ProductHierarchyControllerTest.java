package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.configuration.SlashFilter;
import com.marksandspencer.producthierarchy.configuration.WebConfig;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.handler.exception.RestResponseEntityExceptionHandler;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyFactory;
import com.mongodb.MongoException;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import java.util.ArrayList;

import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildPostBodyRequestValues;
import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildTestChildValues;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;


@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductHierarchyControllerTest {

    private static final String PARAM_PAGE_NO = "page";

    private static final String PARAM_PAGE_SIZE = "size";

    private static final String PARAM_NODE_LEVEL = "nodeLevel";

    private static final String PARAM_NODE_VALUE = "nodeValue";

    private static final String PARAM_PARENT_NODE_LEVEL = "parentLevel";

    private static final String PARAM_CHILDREN_NODE_LEVEL = "childrenNodeLevel";

    private static final String PRODUCT_HIERARCHY_PATH_LISTING = "/api/producthierarchy/v1/listing";

    private static final String GET_PARENT_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/parents/levels/{" + PARAM_PARENT_NODE_LEVEL + "}";

    private static final String GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/parents/levels/{" + PARAM_PARENT_NODE_LEVEL + "}";

    private static final String GET_CHILDREN_AT_LEVEL_PATH = "/api/producthierarchy/v1/nodes/levels/{" + PARAM_NODE_LEVEL + "}/{" + PARAM_NODE_VALUE + "}/children/levels/{" + PARAM_CHILDREN_NODE_LEVEL + "}";

    private static final String GET_PARENT_NODE_SCHEMA_JSON = "contract/raml/responses/get-parent-node.schema.json";

    private static final String GET_PARENT_NODE_SCHEMA_FOR_CHILD_NODES_POST_REQUEST_JSON = "contract/raml/responses/get-parent-nodes-multiple-child-nodes.schema.json";

    private static final String GET_CHILD_NODES_SCHEMA_JSON = "contract/raml/responses/get-child-nodes.schema.json";

    private static final String ERROR_SCHEMA_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final String ERROR_MESSAGE_TEXT = "ErrorMessage";

    private static final int DEFAULT_NUM_OF_CHILDREN = 1;

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final String INVALID_LEVEL = "09";

    private static final String LEVEL_5 = "05";

    private static final String LEVEL_8 = "08";

    private static final int INVALID_MAX_NODE_VALUE = 51;

    @Mock
    private ProductHierarchyService productHierarchyService;

    private ProductHierarchyNode testNode;

    private NodeWithParent defaultNodeWithParent;

    private NodeWithChildren defaultPagenatedNodeWithChildren;

    private PageRequest defaultPageRequest;

    @BeforeEach
    public void setup() {
        SlashFilter slashFilter = new SlashFilter();
        final MockMvcBuilder mocMvcBuilder = MockMvcBuilders
                .standaloneSetup(new ProductHierarchyController(productHierarchyService))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new RestResponseEntityExceptionHandler())
                .addFilters(slashFilter);
        RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);

        initTestData();
    }

    @Test
    public void shouldGetParentForChild() {
        when(productHierarchyService.getNodeWithParentAtLevel(childValue(), childLevel(), parentLevel())).thenReturn(defaultNodeWithParent);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel(), childValue(), parentLevel())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_JSON))
                .body("value", is(childValue()))
                .body("level", is(childLevel()))
                .body("description", is(childDescription()))
                .body("parent.value", is(parentValue()))
                .body("parent.level", is(parentLevel()))
                .body("parent.description", is(parentDescription()));
    }

    @Test
    public void shouldGetParentForChildNodesUsingPostRequest() {

        when(productHierarchyService.getNodesWithParentAtLevel(asList(childValue()), childLevel(), parentLevel())).thenReturn(asList(defaultNodeWithParent));

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel(), parentLevel())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_PARENT_NODE_SCHEMA_FOR_CHILD_NODES_POST_REQUEST_JSON))
                .body("[0].value", is(childValue()))
                .body("[0].level", is(childLevel()))
                .body("[0].description", is(childDescription()))
                .body("[0].parent.value", is(parentValue()))
                .body("[0].parent.level", is(parentLevel()))
                .body("[0].parent.description", is(parentDescription()));
    }

    @Test
    public void shouldReturn404ErrorMessageIfParentNotFoundForChild() {
        when(productHierarchyService.getNodeWithParentAtLevel(childValue(), childLevel(), parentLevel())).thenThrow(new NoNodeFoundException(ERROR_MESSAGE_TEXT));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel(), childValue(), parentLevel())
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON))
                .body("message", is(ERROR_MESSAGE_TEXT));
    }

    @Test
    public void shouldReturn200StatusCodeIfParentNotFoundForChildPostRequest() {

        when(productHierarchyService.getNodesWithParentAtLevel(asList(childValue()), childLevel(), parentLevel())).thenReturn(new ArrayList<>());

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel(), parentLevel())
                .then()
                .statusCode(200);

    }

    @Test
    public void shouldReturn405IfChildValueNotProvidedWhenGettingParent() {
        final String childValue = "";

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel(), childValue, parentLevel())
                .then()
                .statusCode(405);


        verify(productHierarchyService, never()).getNodeWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400IfChildValueNotProvidedWhenGettingParentForPostRequest() {

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(null))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel(), parentLevel())
                .then()
                .statusCode(400);

        verify(productHierarchyService, never()).getNodesWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400IfNoOfChildNodeListExceedMaxAllowedWhenGettingParent() {

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(buildTestChildValues(INVALID_MAX_NODE_VALUE)))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel(), parentLevel())
                .then()
                .statusCode(400);

        verify(productHierarchyService, never()).getNodesWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn405IfChildLevelNotProvidedWhenGettingParent() {
        final String childLevel = "";

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel, childValue(), parentLevel())
                .then()
                .statusCode(405);

        verify(productHierarchyService, never()).getNodeWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn404IfChildLevelNotProvidedWhenGettingParentForPostRequest() {
        final String childLevel = "";
        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel, parentLevel())
                .then()
                .statusCode(404);

        verify(productHierarchyService, never()).getNodesWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn404IfParentLevelNotProvidedWhenGettingParent() {
        final String parentLevel = "";

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel(), childValue(), parentLevel)
                .then()
                .statusCode(404);

        verify(productHierarchyService, never()).getNodeWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn404IfParentLevelNotProvidedWhenGettingParentForPostRequest() {
        final String parentLevel = "";

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel(), parentLevel)
                .then()
                .statusCode(404);

        verify(productHierarchyService, never()).getNodesWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400IfChildLevelInvalidWhenGettingParent() {
        final String childLevel = INVALID_LEVEL;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel, childValue(), parentLevel())
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodeWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400IfChildLevelInvalidWhenGettingParentForPostRequest() {
        final String childLevel = INVALID_LEVEL;

        given()
                .contentType(ContentType.JSON)
                .accept(APPLICATION_JSON_VALUE)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel, parentLevel())
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodesWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400MessageIfParentLevelInvalidWhenGettingParent() {
        final String parentLevel = INVALID_LEVEL;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel(), childValue(), parentLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodeWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400MessageIfParentLevelInvalidWhenGettingParentForPostRequest() {
        final String parentLevel = INVALID_LEVEL;

        given()
                .contentType(ContentType.JSON)
                .accept(APPLICATION_JSON_VALUE)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel(), parentLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodesWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400MessageIfParentLevelBiggerThanChildLevel() {
        final String childLevel = LEVEL_5;
        final String parentLevel = LEVEL_8;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel, childValue(), parentLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodeWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400MessageIfParentLevelBiggerThanChildLevelForPostRequest() {
        final String childLevel = LEVEL_5;
        final String parentLevel = LEVEL_8;

        given()
                .contentType(ContentType.JSON)
                .accept(APPLICATION_JSON_VALUE)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel, parentLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodesWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400MessageIfParentLevelSameAsChildLevel() {
        final String childLevel = LEVEL_5;
        final String parentLevel = LEVEL_5;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel, childValue(), parentLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodeWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn400MessageIfParentLevelSameAsChildLevelForPostRequest() {
        final String childLevel = LEVEL_5;
        final String parentLevel = LEVEL_5;

        given()
                .contentType(ContentType.JSON)
                .accept(APPLICATION_JSON_VALUE)
                .body(buildPostBodyRequestValues(childValue()))
                .when()
                .post(GET_PARENT_AT_LEVEL_FOR_CHILD_NODES_POST_REQUEST_PATH, childLevel, parentLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodesWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn500ErrorMessageForOtherExceptionsWhenGettingParent() {
        when(productHierarchyService.getNodeWithParentAtLevel(childValue(), childLevel(), parentLevel())).thenThrow(new NullPointerException(ERROR_MESSAGE_TEXT));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_PARENT_AT_LEVEL_PATH, childLevel(), childValue(), parentLevel())
                .then()
                .statusCode(500)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON))
                .body("message", containsString("Internal Server Error  :  Error Reference:"));
    }

    @Test
    public void shouldGetChildrenForParent() {
        when(productHierarchyService.getNodeWithChildrenAtLevel(eq(parentValue()), eq(parentLevel()), eq(childLevel()), any(Pageable.class))).thenReturn(defaultPagenatedNodeWithChildren);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue(), childLevel())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(GET_CHILD_NODES_SCHEMA_JSON))
                .body("value", is(parentValue()))
                .body("level", is(parentLevel()))
                .body("description", is(parentDescription()))
                .root("children.content")
                .body("size()", is(DEFAULT_NUM_OF_CHILDREN))
                .body("[0].value", is(childValue()))
                .body("[0].level", is(childLevel()))
                .body("[0].description", is(childDescription()));
    }

    @Test
    public void shouldGetPagenatedListOfChildrenForParent() {

        when(productHierarchyService.getNodeWithChildrenAtLevel(eq(parentValue()), eq(parentLevel()), eq(childLevel()), eq(defaultPageRequest))).thenReturn(defaultPagenatedNodeWithChildren);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .queryParam(PARAM_PAGE_NO, PAGE_NO)
                .queryParam(PARAM_PAGE_SIZE, PAGE_SIZE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue(), childLevel())
                .then()
                .statusCode(200)
                .root("children")
                .body("content.size()", is(DEFAULT_NUM_OF_CHILDREN))
                .body("totalElements", is(DEFAULT_NUM_OF_CHILDREN))
                .body("number", is(PAGE_NO))
                .body("size", is(PAGE_SIZE))
                .body("totalPages", is(roundUp(DEFAULT_NUM_OF_CHILDREN, PAGE_SIZE)))
                .body("numberOfElements", is(DEFAULT_NUM_OF_CHILDREN))
                .body("first", is(PAGE_NO == 0))
                .body("last", is(PAGE_SIZE > DEFAULT_NUM_OF_CHILDREN));
    }

    @Test
    public void shouldReturn404ErrorMessageIfNoChildrenFoundForParent() {
        when(productHierarchyService.getNodeWithChildrenAtLevel(eq(parentValue()), eq(parentLevel()), eq(childLevel()), any(Pageable.class))).thenThrow(new NoNodeFoundException(ERROR_MESSAGE_TEXT));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue(), childLevel())
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));
    }

    @Test
    public void shouldReturn404IfParentValueNotProvidedWhenGettingChildren() {
        final String parentValue = "";

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue, childLevel())
                .then()
                .statusCode(404);

        verify(productHierarchyService, never()).getNodeWithChildrenAtLevel(any(), any(), any(), any());
    }

    @Test
    public void shouldReturn404IfParentLevelNotProvidedWhenGettingChildren() {
        final String parentLevel = "";

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel, parentValue(), childLevel())
                .then()
                .statusCode(404);

        verify(productHierarchyService, never()).getNodeWithChildrenAtLevel(any(), any(), any(), any());
    }

    @Test
    public void shouldReturn404IfChildrenLevelNotProvidedWhenGettingChildren() {
        final String childrenLevel = "";

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue(), childrenLevel)
                .then()
                .statusCode(404);

        verify(productHierarchyService, never()).getNodeWithChildrenAtLevel(any(), any(), any(), any());
    }

    @Test
    public void shouldReturn400IfParentLeveInvalidWhenGettingChildren() {
        final String parentLevel = INVALID_LEVEL;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel, parentValue(), childLevel())
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodeWithChildrenAtLevel(any(), any(), any(), any());
    }

    @Test
    public void shouldReturn400IfChildrenLevelInvalidWhenGettingChildren() {
        final String childrenLevel = INVALID_LEVEL;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue(), childrenLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodeWithChildrenAtLevel(any(), any(), any(), any());
    }

    @Test
    public void shouldReturn400MessageIfParentLevelBiggerThanChildrenLevel() {
        final String childrenLevel = LEVEL_5;
        final String parentLevel = LEVEL_8;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel, parentValue(), childrenLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodeWithChildrenAtLevel(any(), any(), any(), any());
    }

    @Test
    public void shouldReturn400MessageIfParentLevelSameAsChildrenLevel() {
        final String childrenLevel = LEVEL_5;
        final String parentLevel = LEVEL_5;

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel, parentValue(), childrenLevel)
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));

        verify(productHierarchyService, never()).getNodeWithParentAtLevel(any(), any(), any());
    }

    @Test
    public void shouldReturn500ForOtherExceptionsWhenGettingChildren() {
        when(productHierarchyService.getNodeWithChildrenAtLevel(eq(parentValue()), eq(parentLevel()), eq(childLevel()), any(Pageable.class))).thenThrow(new IllegalArgumentException(ERROR_MESSAGE_TEXT));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue(), childLevel())
                .then()
                .statusCode(500)
                .body(matchesJsonSchemaInClasspath(ERROR_SCHEMA_JSON));
    }

    @Test
    public void shouldThrowInternalServerErrorForDbDownException() {
        when(productHierarchyService.getNodeWithChildrenAtLevel(eq(parentValue()), eq(parentLevel()), eq(childLevel()), any(Pageable.class))).thenThrow(new MongoException("my mongo ex"));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue(), childLevel())
                .then()
                .statusCode(500)
                .body(not(containsString("my mongo ex"))).body(containsString(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase()));

        verify(productHierarchyService, times(1)).getNodeWithChildrenAtLevel(any(), any(), any(), any());
    }

    @Test
    public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
        when(productHierarchyService.getNodeWithChildrenAtLevel(eq(parentValue()), eq(parentLevel()), eq(childLevel()), any(Pageable.class))).thenThrow(new AsyncRequestTimeoutException());

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(GET_CHILDREN_AT_LEVEL_PATH, parentLevel(), parentValue(), childLevel())
                .then()
                .statusCode(503)
                .body(containsString(HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));

        verify(productHierarchyService, times(1)).getNodeWithChildrenAtLevel(any(), any(), any(), any());
    }

    @Test
    public void shouldThrowInternalServerErrorForListingErrorHandledByResponseEntityExceptionHandler() {
        when(productHierarchyService.getProductHierarchyListing(any(Pageable.class))).thenThrow(new AsyncRequestTimeoutException());

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(PRODUCT_HIERARCHY_PATH_LISTING)
                .then()
                .statusCode(503)
                .body(containsString(HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));

        verify(productHierarchyService, times(1)).getProductHierarchyListing(any());
    }


    private void initTestData() {
        testNode = ProductHierarchyFactory.createDefaultItemWithDepartment();

        defaultNodeWithParent = ProductHierarchyFactory.createNodeWithParentFor(testNode);

        defaultPagenatedNodeWithChildren = ProductHierarchyFactory.createNodeWithChildrenFor(testNode);

        defaultPageRequest =  PageRequest.of(PAGE_NO, PAGE_SIZE);
        final PageImpl page = new PageImpl(defaultPagenatedNodeWithChildren.getChildren().getContent(), defaultPageRequest, DEFAULT_NUM_OF_CHILDREN);
        defaultPagenatedNodeWithChildren.setChildren(page);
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

    private String parentValue() {
        return testNode.getParents().get(0).getValue();
    }

    private String parentLevel() {
        return testNode.getParents().get(0).getLevel();
    }

    private String parentDescription() {
        return testNode.getParents().get(0).getDescription();
    }

    private int roundUp(final int num, final int divisor) {
        return (num + divisor - 1) / divisor;
    }


}