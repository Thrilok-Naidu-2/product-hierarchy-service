package com.marksandspencer.producthierarchy;

import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.producthierarchy.configuration.UserConfig;
import com.marksandspencer.producthierarchy.domain.response.ProductHierarchyCountResponse;
import com.marksandspencer.producthierarchy.factory.ProductHierarchyFactory;
import com.marksandspencer.producthierarchy.service.ProductHierarchyMetaService;
import com.mongodb.MongoException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false", "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AcceptanceTest {

	public static final String QUERY_PARAM_FROMDATE = "fromDate";

	public static final String QUERY_PARAM_TODATE = "toDate";

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String productHierarchyMetaServiceUri = "/api/meta/v1/";

    private static final String META_SERVICE_GETTABDATA_PATH = "/api/meta/gettabdata";

    @MockBean(name = "productHierarchyMetaService")
	private ProductHierarchyMetaService productHierarchyMetaService;

	private final String getProductHierarchyCountsPath = "count/";

	private final String getProductHierarchyDataIntegrityPath = "data/integrity";

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private static final String hiddenErrorMessage = "test error message that should not be output in response body";

	private final String message = "message";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	@Autowired
	private UserConfig userConfig;

	@RegisterExtension
	public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

	@BeforeAll
	public static void setUpEnvVars() {
		System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
	}

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@BeforeEach
	public void setup() {
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@Test
	public void shouldGetProductHierarchyCount() {
		final String path = baseUrl + port + productHierarchyMetaServiceUri + getProductHierarchyCountsPath;
		when(productHierarchyMetaService.getProductHierarchyCount()).thenReturn(new ProductHierarchyCountResponse(100L));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("count", equalTo(100));
		verify(productHierarchyMetaService, times(1)).getProductHierarchyCount();
	}

	@Test
	public void shouldThrowInternalServerErrorForDbDownException() {
		final String path = baseUrl + port + productHierarchyMetaServiceUri + getProductHierarchyDataIntegrityPath;
		when(productHierarchyMetaService.getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr)).thenThrow(new MongoException(hiddenErrorMessage));

		given().config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.get(path).then().statusCode(org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR)
				.body(message, not(containsString(hiddenErrorMessage)));
		verify(productHierarchyMetaService, times(1)).getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr);
	}

	@Test
	public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
		final String path = baseUrl + port + productHierarchyMetaServiceUri + getProductHierarchyDataIntegrityPath;
		when(productHierarchyMetaService.getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr)).thenThrow(new AsyncRequestTimeoutException());

		given().config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.get(path).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
				.body(message, not(containsString(hiddenErrorMessage)))
				.and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));
		verify(productHierarchyMetaService, times(1)).getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr);
	}

	@Test
	public void shouldReturnProductHierarchyIntegrityDataForDateRange() {
		final String path = baseUrl + port + productHierarchyMetaServiceUri + getProductHierarchyDataIntegrityPath;
		when(productHierarchyMetaService.getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr)).thenReturn(ProductHierarchyFactory.getProductHierarchyIntegrityData());

		given().config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
				.get(path).then().statusCode(HttpStatus.SC_OK)
				.body("status", equalTo("Completed"));
		verify(productHierarchyMetaService, times(1)).getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr);
	}

    @Test
    public void shouldGetTabData() {
        final String path = baseUrl + port + META_SERVICE_GETTABDATA_PATH;
        given()
                .config(relaxedValidationConfig)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(containsString("tabData"));
    }
}
