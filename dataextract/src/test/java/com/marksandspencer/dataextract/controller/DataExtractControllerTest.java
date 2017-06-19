package com.marksandspencer.dataextract.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.reponse.CompletedResponse;
import com.marksandspencer.dataextract.domain.reponse.DataExtractResponse;
import com.marksandspencer.dataextract.domain.reponse.ErrorResponse;
import com.marksandspencer.dataextract.domain.reponse.InProgressResponse;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;

import static com.marksandspencer.dataextract.configuration.Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;
import static com.marksandspencer.dataextract.domain.reponse.ResponseStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.reponse.ResponseStatus.ERROR;
import static com.marksandspencer.dataextract.domain.reponse.ResponseStatus.STARTED;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractControllerTest {

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final Instant CREATED_AT = Instant.parse("2017-06-19T12:20:30.456Z");

    private static final Instant EXPIRES_AT = Instant.parse("2017-06-19T13:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final int HTTP_CODE_INTERNAL_SERVER_ERROR = 500;

    private static final String PRODUCT_HIERARCHY_DATAEXTRACT_PATH = "/api/producthierarchy/v1/dataextract";

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    private static final InProgressResponse STARTED_RESPONSE = new InProgressResponse(STARTED, SAS_TEST_URL, DATA_EXTRACTION_HAS_STARTED_MESSAGE, CURRENT_TIME, EXPECTED_AT);

    private static final InProgressResponse IN_PROGRESS_RESPONSE = new InProgressResponse(STARTED, SAS_TEST_URL, DATA_EXTRACTION_HAS_STARTED_MESSAGE, CURRENT_TIME, EXPECTED_AT);

    private static final CompletedResponse COMPLETED_RESPONSE = new CompletedResponse(COMPLETED, SAS_TEST_URL, CREATED_AT, EXPIRES_AT);

    private static final ErrorResponse ERROR_RESPONSE = new ErrorResponse(ERROR, TEST_EXCEPTION_MESSAGE);

    private MockMvc mockMvc;

    @InjectMocks
    private DataExtractController mockDataExtractController;

    @Mock
    private DataExtractService mockDataExtractService;

    @Mock
    private ResponseBuilder responseBuilder;

    @Before
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(mockDataExtractController).build();
    }

    @Test
    public void shouldStartNewExtractionWhenExtractionNotRunningAndNeedForNewExtract() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.needNewExtract()).thenReturn(true);
        when(responseBuilder.createStartedReponse()).thenReturn(STARTED_RESPONSE);

        mockMvc
                .perform(get(PRODUCT_HIERARCHY_DATAEXTRACT_PATH))
                .andExpect(status().is(HTTP_CODE_ACCEPTED))
                .andExpect(content().json(asJson(STARTED_RESPONSE)));

        verify(mockDataExtractService, times(1)).extractData();
    }

    @Test
    public void shouldOnlyNotifyAboutOngoingExtractionWhenExtractionIsRunningAndNeedNewExtract() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(true);
        when(mockDataExtractService.needNewExtract()).thenReturn(true);

        runAndAssertInProgressResponse();
    }

    @Test
    public void shouldOnlyNotifyAboutOngoingExtractionWhenExtractionIsRunningAndNoNeedForNewExtract() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(true);
        when(mockDataExtractService.needNewExtract()).thenReturn(false);

        runAndAssertInProgressResponse();
    }

    private void runAndAssertInProgressResponse() throws Exception {
        when(responseBuilder.createInProgressReponse()).thenReturn(IN_PROGRESS_RESPONSE);

        mockMvc
                .perform(get(PRODUCT_HIERARCHY_DATAEXTRACT_PATH))
                .andExpect(status().is(HTTP_CODE_ACCEPTED))
                .andExpect(content().json(asJson(IN_PROGRESS_RESPONSE)));

        verify(mockDataExtractService, never()).extractData();
    }

    @Test
    public void shouldReturnCompletedResponseWhenNoExtractionIsRunningAndNoNeedForNewExtract() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.needNewExtract()).thenReturn(false);
        when(responseBuilder.createCompletedReponse()).thenReturn(COMPLETED_RESPONSE);

        mockMvc
                .perform(get(PRODUCT_HIERARCHY_DATAEXTRACT_PATH))
                .andExpect(status().is(HTTP_CODE_CREATED))
                .andExpect(content().json(asJson(COMPLETED_RESPONSE)));

        verify(mockDataExtractService, never()).extractData();
    }

    @Test
    public void shouldReturnErrorMessageForException() throws Exception {
        Throwable throwable = new NullPointerException(TEST_EXCEPTION_MESSAGE);
        when(mockDataExtractService.isDataExtractionRunning()).thenThrow(throwable);
        when(responseBuilder.createErrorReponse(throwable)).thenReturn(ERROR_RESPONSE);

        mockMvc
                .perform(get(PRODUCT_HIERARCHY_DATAEXTRACT_PATH))
                .andExpect(status().is(HTTP_CODE_INTERNAL_SERVER_ERROR))
                .andExpect(content().json(asJson(ERROR_RESPONSE)));
    }

    private String asJson(DataExtractResponse response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }

}
