package com.marksandspencer.producthierarchy.controller;


import com.marksandspencer.producthierarchy.domain.ProductHierarchyIntegrityData;
import com.marksandspencer.producthierarchy.domain.response.ProductHierarchyCountResponse;
import com.marksandspencer.producthierarchy.factory.ProductHierarchyFactory;
import com.marksandspencer.producthierarchy.service.ProductHierarchyMetaService;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyMetaServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.File;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class ProductHierarchyMetaControllerTest {

	private static final String META_SERVICE_PATH = "/api/meta/v1/";

	private static final String COUNT_PATH = META_SERVICE_PATH + "count";

	private static final String DATA_INTEGRITY_PATH = META_SERVICE_PATH + "data/integrity";

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private final ProductHierarchyIntegrityData defaultProductHierarchyIntegrityData = ProductHierarchyFactory.getProductHierarchyIntegrityData();

	private final ProductHierarchyMetaService productHierarchyMetaService = mock(ProductHierarchyMetaServiceImpl.class);

	public static final String QUERY_PARAM_FROMDATE = "fromDate";

	public static final String QUERY_PARAM_TODATE = "toDate";


	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

	private static final String CONTRACT_RAML_RESPONSES_GET_PRODUCT_HIERARCHY_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-producthierarchy-integrity-data-200.schema.json";


	@BeforeEach
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new ProductHierarchyMetaController(productHierarchyMetaService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldGetProductHierarchyCount() throws Exception {
		when(productHierarchyMetaService.getProductHierarchyCount()).thenReturn(new ProductHierarchyCountResponse(100L));

		given()
				.when()
				.get(COUNT_PATH)
				.then()
				.statusCode(SC_OK)
				.body("count", equalTo(100));
		verify(productHierarchyMetaService, times(1)).getProductHierarchyCount();
	}

	@Test
	public void shouldReturnSuccessForProductHierarchyDataIntegrityCheck() throws Exception {
		File file = new File(Thread.currentThread().getContextClassLoader().getResource("test-data.csv").getFile());
		MockMultipartFile firstFile = new MockMultipartFile("data", "filename.txt", "text/plain", "0000001643171231".getBytes());
		when(productHierarchyMetaService.reconcileProductHierarchyData(fromDateStr, toDateStr, firstFile)).thenReturn(defaultProductHierarchyIntegrityData);

		given()
				.multiPart(file)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.when()
				.post(DATA_INTEGRITY_PATH)
				.then()
				.statusCode(SC_OK);
	}

	@Test
	public void shouldReturnSuccessForProductHierarchyIntegrityDataListForDateRange() throws Exception {
		when(productHierarchyMetaService.getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr)).thenReturn(defaultProductHierarchyIntegrityData);

		given()
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.when()
				.get(DATA_INTEGRITY_PATH)
				.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_PRODUCT_HIERARCHY_INTEGRITY_DATA_200_SCHEMA_JSON));
		verify(productHierarchyMetaService, times(1)).getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr);
	}

}
