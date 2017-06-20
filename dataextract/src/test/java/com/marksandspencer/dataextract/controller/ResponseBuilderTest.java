package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.reponse.CompletedResponse;
import com.marksandspencer.dataextract.domain.reponse.ErrorResponse;
import com.marksandspencer.dataextract.domain.reponse.InProgressResponse;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;

import static com.marksandspencer.dataextract.configuration.Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;
import static com.marksandspencer.dataextract.configuration.Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE;
import static com.marksandspencer.dataextract.domain.reponse.ResponseStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.reponse.ResponseStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.reponse.ResponseStatus.STARTED;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ResponseBuilderTest {

    private static final Instant CURRENT_TIME = Instant.parse("2017-06-19T10:20:30.456Z");

    private static final Instant EXPECTED_AT = Instant.parse("2017-06-19T11:20:30.456Z");

    private static final Instant CREATED_AT = Instant.parse("2017-06-19T12:20:30.456Z");

    private static final Instant EXPIRES_AT = Instant.parse("2017-06-19T13:20:30.456Z");

    private static final String SAS_TEST_URL = "https://sastesturl";

    private static final String TEST_EXCEPTION_MESSAGE = "TestException";

    @Mock
    private ExtractUtility extractUtility;

    @Mock
    private DataExtractService dataExtractService;

    @Mock
    private CloudBlobService cloudBlobService;

    @Mock
    private DataExtractStatus dataExtractStatus;

    @InjectMocks
    private ResponseBuilder responseBuilder;

    @Test
    public void createStartedReponse() {
        when(extractUtility.getCurrentTime()).thenReturn(CURRENT_TIME);
        when(extractUtility.getExpectedTime(CURRENT_TIME)).thenReturn(EXPECTED_AT);
        when(cloudBlobService.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);

        InProgressResponse startedReponse = responseBuilder.createStartedReponse();

        InProgressResponse expectedResponse = new InProgressResponse(STARTED, SAS_TEST_URL, DATA_EXTRACTION_HAS_STARTED_MESSAGE, CURRENT_TIME, EXPECTED_AT);
        assertEquals(expectedResponse, startedReponse);
    }

    @Test
    public void createInProgressReponse() {
        when(dataExtractService.getDataExtractStatus()).thenReturn(dataExtractStatus);
        when(dataExtractStatus.getExtractTime()).thenReturn(CURRENT_TIME);
        when(extractUtility.getExpectedTime(CURRENT_TIME)).thenReturn(EXPECTED_AT);
        when(cloudBlobService.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);

        InProgressResponse inProgressReponse = responseBuilder.createInProgressReponse();

        InProgressResponse expectedResponse = new InProgressResponse(IN_PROGRESS, SAS_TEST_URL, DATA_EXTRACTION_NOT_COMPLETED_MESSAGE, CURRENT_TIME, EXPECTED_AT);
        assertEquals(expectedResponse, inProgressReponse);
    }

    @Test(expected = IllegalStateException.class)
    public void createInProgressReponseThrowsExceptionIfNoExtractStatus() {
        when(dataExtractService.getDataExtractStatus()).thenReturn(null);
        responseBuilder.createInProgressReponse();
    }

    @Test
    public void createCompeletedReponse() {
        when(dataExtractService.getDataExtractStatus()).thenReturn(dataExtractStatus);
        when(dataExtractStatus.getExtractTime()).thenReturn(CREATED_AT);
        when(extractUtility.getExpiryTime(CREATED_AT)).thenReturn(EXPIRES_AT);
        when(cloudBlobService.getSharedAccessSignatureUriWithPolicy()).thenReturn(SAS_TEST_URL);

        CompletedResponse completedReponse = responseBuilder.createCompletedReponse();

        CompletedResponse expectedResponse = new CompletedResponse(COMPLETED, SAS_TEST_URL, CREATED_AT, EXPIRES_AT);
        assertEquals(expectedResponse, completedReponse);
    }

    @Test(expected = IllegalStateException.class)
    public void createCompeletedReponsThrowsExceptionIfNoExtractStatus() {
        when(dataExtractService.getDataExtractStatus()).thenReturn(null);
        responseBuilder.createCompletedReponse();
    }

    @Test
    public void createErrorReponse() {
        Throwable throwable = new IllegalArgumentException(TEST_EXCEPTION_MESSAGE);

        ErrorResponse completedReponse = responseBuilder.createErrorReponse(throwable);

        ErrorResponse expectedResponse = new ErrorResponse(TEST_EXCEPTION_MESSAGE);
        assertEquals(expectedResponse, completedReponse);
    }

}