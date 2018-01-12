package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.exception.handler.RestResponseEntityExceptionHandler;
import com.marksandspencer.producthierarchy.factory.NodeCharacteristicsFactory;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RunWith(MockitoJUnitRunner.class)
public class ProductHierarchyCharacteristicsControllerTest {
    @Mock
    private ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;

    private NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.getNodeCharacteristics();

    private static final String NODE_ID = "F8-FD";

    private static final String ENDPOINT = "/api/producthierarchy/v1/characteristics/" + NODE_ID;

    private static final String NODE_CHARACTERISTICS_JSON_SCHEMA = "contract/raml/responses/get-node-characteristics.schema.json";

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
}
