package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.exception.EventMessageHandlerException;
import com.marksandspencer.producthierarchy.exception.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.producthierarchy.factory.NodeCharacteristicsFactory;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildPostBodyRequestValues;
import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildTestChildValues;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static java.util.Arrays.asList;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.is;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ProductHierarchyCharacteristicsControllerTest {
    @Mock
    private ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;

    private NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.getNodeCharacteristics();

    private static final String NODE_ID = "F8-FD";

    private static final String TAX_CODES = "TaxCode1";

    private static final String ENDPOINT = "/api/producthierarchy/v1/characteristics/" + NODE_ID;

    private static final String NODE_CHARACTERISTICS_JSON_SCHEMA = "contract/raml/responses/get-node-characteristics.schema.json";

    private static final MessageResponse NODE_TAX_CODES_POST_SUCCESS_MESSAGE = new MessageResponse("The Node Ids: [F8-FD] with Tax codes have been successfully sent for update");

    private static final String DUPLICATE_NODE_ID_ERROR_MESSAGE = "Duplicate NodeIds: [F8-FD] found in the input request";

    private static final String NODE_TAX_CODES_POST_REQUEST_PATH = "/api/producthierarchy/v1/characteristics/nodeTaxCodes";

    private static final String CONTRACT_RAML_RESPONSES_SUCCESS_JSON = "contract/raml/common/common-success-response.schema.json";

    private static final String CONTRACT_RAML_RESPONSES_ERROR_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final int INVALID_MAX_NODE_VALUE = 51;

    private static final String EVENT_UPDATE_ERROR_MESSAGE = "Error occurred while processing the update request for Nodes with TaxCodes";


    @BeforeEach
    public void setup() {
        final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductHierarchyCharacteristicsController(productHierarchyCharacteristicsService)).setControllerAdvice(new RestResponseEntityExceptionHandler());

        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
    }

    @Test
    public void shouldGetNodeCharacteristics() {
        when(productHierarchyCharacteristicsService.getNodeCharacteristicsByID(NODE_ID)).thenReturn(nodeCharacteristics);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(NODE_CHARACTERISTICS_JSON_SCHEMA));
    }

    @Test
    public void shouldReturn404IfNodeCharacteristicsNotAvailable() {
        when(productHierarchyCharacteristicsService.getNodeCharacteristicsByID(NODE_ID)).thenReturn(null);

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(ENDPOINT)
                .then()
                .statusCode(SC_NOT_FOUND);
    }

    @Test
    public void shouldUpdateNodeTaxCodesForUpdate() {

        List<NodeTaxCode> nodeTaxCodes = asList(new NodeTaxCode(NODE_ID, TAX_CODES));
        final List<String> nodeIds = nodeTaxCodes.stream().map(nodeTaxCode -> nodeTaxCode.getNodeId()).collect(Collectors.toList());

        when(productHierarchyCharacteristicsService.updateNodeTaxCodes(nodeTaxCodes)).thenReturn(NODE_TAX_CODES_POST_SUCCESS_MESSAGE);

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(nodeTaxCodes))
                .when()
                .post(NODE_TAX_CODES_POST_REQUEST_PATH)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_SUCCESS_JSON))
                .body("message", is("The Node Ids: " +  Arrays.toString(nodeIds.toArray()) + " with Tax codes have been successfully sent for update"));
    }

    @Test
    public void shouldReturn400IfNodeIdsExceedMaxAllowedForUpdate() {

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(buildTestChildValues(INVALID_MAX_NODE_VALUE)))
                .when()
                .post(NODE_TAX_CODES_POST_REQUEST_PATH)
                .then()
                .statusCode(400);

        verify(productHierarchyCharacteristicsService, never()).updateNodeTaxCodes(any());
    }

    @Test
    public void shouldReturn400IfInvalidNodeTaxValuesSentForUpdate() {

        given()
                .contentType(ContentType.JSON)
                .body("[]")
                .when()
                .post(NODE_TAX_CODES_POST_REQUEST_PATH)
                .then()
                .statusCode(400);

        verify(productHierarchyCharacteristicsService, never()).updateNodeTaxCodes(any());
    }

    @Test
    public void shouldReturn400IfNoNodeTaxCodeSentForUpdate() {

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(null))
                .when()
                .post(NODE_TAX_CODES_POST_REQUEST_PATH)
                .then()
                .statusCode(400);

        verify(productHierarchyCharacteristicsService, never()).updateNodeTaxCodes(any());
    }

    @Test
    public void shouldReturn400IfDuplicateNodeIdsPresentInRequest() {
        List<NodeTaxCode> nodeTaxCodes = asList(new NodeTaxCode(NODE_ID, TAX_CODES), new NodeTaxCode(NODE_ID, TAX_CODES));

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(nodeTaxCodes))
                .when()
                .post(NODE_TAX_CODES_POST_REQUEST_PATH)
                .then()
                .statusCode(400)
                .body("message", is(DUPLICATE_NODE_ID_ERROR_MESSAGE));

        verify(productHierarchyCharacteristicsService, never()).updateNodeTaxCodes(any());
    }

    @Test
    public void shouldReturn404IfNodeTaxUpdateFailToProcessRequest() {

        List<NodeTaxCode> nodeTaxCodes = asList(new NodeTaxCode(NODE_ID, TAX_CODES), new NodeTaxCode(NODE_ID, TAX_CODES));

        when(productHierarchyCharacteristicsService.updateNodeTaxCodes(nodeTaxCodes)).thenThrow(new EventMessageHandlerException(EVENT_UPDATE_ERROR_MESSAGE));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(NODE_TAX_CODES_POST_REQUEST_PATH)
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_JSON));

    }
}
