package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;
import com.marksandspencer.producthierarchy.exception.EventMessageHandlerException;
import com.marksandspencer.producthierarchy.exception.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.producthierarchy.factory.NodeCharacteristicsFactory;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildPostBodyRequestValues;
import static com.marksandspencer.producthierarchy.testutils.NodeValueFactory.buildTestChildValues;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static java.util.Arrays.asList;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RunWith(MockitoJUnitRunner.class)
public class ProductHierarchyCharacteristicsControllerTest {
    @Mock
    private ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;

    private NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.getNodeCharacteristics();

    private static final String NODE_ID = "F8-FD";

    private static final String TAX_CODES = "TaxCode1";

    private static final String ENDPOINT = "/api/producthierarchy/v1/characteristics/" + NODE_ID;

    private static final String NODE_CHARACTERISTICS_JSON_SCHEMA = "contract/raml/responses/get-node-characteristics.schema.json";

    private static final MessageResponse NODEID_TAXCODES_POST_SUCCESS = new MessageResponse("The Nodes Ids with Tax codes have been successfully sent for Update for processing");

    private static final String NODEID_TAXCODES_POST_REQUEST_PATH = "/api/producthierarchy/v1/characteristics/nodeIdTaxCodes";

    private static final String CONTRACT_RAML_RESPONSES_SUCCESS_JSON = "contract/raml/common/common-success-response.schema.json";

    static final String CONTRACT_RAML_RESPONSES_ERROR_JSON = "contract/raml/common/common-error-response.schema.json";

    private static final int INVALID_MAX_NODE_VALUE = 51;

    private static final String EVENT_UPDATE_ERROR_MESSAGE = "Error occurred while processing the request for NodeIds with TaxCodes update";


    @Before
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
    public void shouldPostNodeIdTaxCodesForJson() {

        List<NodeIdTaxCode> nodeIdTaxCodes = asList(new NodeIdTaxCode(NODE_ID, TAX_CODES));

        when(productHierarchyCharacteristicsService.updateNodeIdTaxCodes(nodeIdTaxCodes)).thenReturn(NODEID_TAXCODES_POST_SUCCESS);
        String s = buildPostBodyRequestValues(nodeIdTaxCodes);

        given()
                .contentType(ContentType.JSON)
                .body(s)
        .when()
                .post(NODEID_TAXCODES_POST_REQUEST_PATH)
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_SUCCESS_JSON));

    }

    @Test
    public void shouldReturn400IfNoOfNodeIdsExceedMaxAllowedForPostRequest() {

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(buildTestChildValues(INVALID_MAX_NODE_VALUE)))
        .when()
                .post(NODEID_TAXCODES_POST_REQUEST_PATH)
        .then()
                .statusCode(400);

        verify(productHierarchyCharacteristicsService, never()).updateNodeIdTaxCodes(any());
    }

    @Test
    public void shouldReturn400IfInvalidRequestFormatSentForPostRequest() {

        given()
                .contentType(ContentType.JSON)
                .body("[]")
        .when()
                .post(NODEID_TAXCODES_POST_REQUEST_PATH)
        .then()
                .statusCode(400);

        verify(productHierarchyCharacteristicsService, never()).updateNodeIdTaxCodes(any());
    }

    @Test
    public void shouldReturn400IfNoNodeIdTaxCodeSentForPostRequest() {

        given()
                .contentType(ContentType.JSON)
                .body(buildPostBodyRequestValues(null))
                .when()
                .post(NODEID_TAXCODES_POST_REQUEST_PATH)
                .then()
                .statusCode(400);

        verify(productHierarchyCharacteristicsService, never()).updateNodeIdTaxCodes(any());
    }

    @Test
    public void shouldReturn404IfUpdateNodeIdServiceFailtoProcessRequest() {

        List<NodeIdTaxCode> nodeIdTaxCodes = asList(new NodeIdTaxCode(NODE_ID, TAX_CODES));

        when(productHierarchyCharacteristicsService.updateNodeIdTaxCodes(nodeIdTaxCodes)).thenThrow(new EventMessageHandlerException(EVENT_UPDATE_ERROR_MESSAGE));

        given()
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .get(NODEID_TAXCODES_POST_REQUEST_PATH)
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_ERROR_JSON));

    }
}
