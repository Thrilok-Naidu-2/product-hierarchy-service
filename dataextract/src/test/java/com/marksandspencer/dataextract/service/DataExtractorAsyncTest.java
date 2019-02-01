package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.exception.ExtractUploadConfirmationException;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.testdata.TestData;
import com.marksandspencer.dataextract.testdata.TestData2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.io.IOException;
import java.util.List;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DataExtractorAsyncTest {

    private static final String JSON_FILE_PATH = "jsonFilePath";

    @Mock
    private MongoRepository<TestData, String> repository;

    @Mock
    private BlobManager blobManager;

    @Mock
    private ExtractUtility extractUtility;

    @Mock
    private DataExtractStatusHelper statusHelper;

    @Mock
    private PostQueryEntityProcessor<TestData, List<TestData2>> postQueryEntityProcessor;

    private DataExtractorAsync<TestData, List<TestData2>> asyncExtractor;

    @Mock
    private List<TestData> queriedDataList;

    @Mock
    private List<TestData2> postProcessedDataList;

    private static final int WAITING_TIME_MS = 300000; //5 MIN

    private static final int SLEEPING_TIME_MS = 5000; // 5 Seconds

    @BeforeEach
    public void setUp() {
        asyncExtractor = new DataExtractorAsync<>(repository, blobManager, extractUtility, statusHelper);
    }

    @Test
    public void shouldCreateDataExtractWithoutTransformingRetrievedEntities() throws IOException , InterruptedException {
        when(repository.findAll()).thenReturn(queriedDataList);
        when(extractUtility.createJsonFile(queriedDataList)).thenReturn(JSON_FILE_PATH);

        createDataExtractAssertSuccess(JSON_FILE_PATH);
    }

    @Test
    public void shouldCreateDataExtractWithTransformingRetrievedEntities() throws IOException , InterruptedException {
        injectPostQueryEntityProcessor(postQueryEntityProcessor);

        when(repository.findAll()).thenReturn(queriedDataList);
        when(postQueryEntityProcessor.process(queriedDataList)).thenReturn(postProcessedDataList);
        when(extractUtility.createJsonFile(postProcessedDataList)).thenReturn(JSON_FILE_PATH);

        createDataExtractAssertSuccess(JSON_FILE_PATH);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingData() throws IOException , InterruptedException {
        when(repository.findAll()).thenThrow(new IllegalArgumentException("Test exception"));

        try {
            asyncExtractor.startFullDataExtractAsync();
            fail("Should receive exception.");
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(blobManager, never()).uploadFileAndWaitForCompletion(anyString() , anyInt() , anyInt());
        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }

    @Test
    public void shouldSetStatusFailedAfterTimeoutWaitingForBlobToBeReady() throws IOException , InterruptedException {
        doThrow(new ExtractUploadConfirmationException("Timed out waiting for blob to be ready")).when(blobManager).uploadFileAndWaitForCompletion(null , WAITING_TIME_MS , SLEEPING_TIME_MS);

        assertThrows(NoExtractCreatedException.class, () -> asyncExtractor.startFullDataExtractAsync());

        verify(statusHelper, times(1)).setExtractionStatus(FAILED);
    }

    private void injectPostQueryEntityProcessor(final PostQueryEntityProcessor<TestData, List<TestData2>> postQueryEntityProcessor) {
        asyncExtractor = new DataExtractorAsync<>(repository, blobManager, extractUtility, statusHelper, postQueryEntityProcessor);
    }

    private void createDataExtractAssertSuccess(String blobFilePath) throws IOException, InterruptedException {
        asyncExtractor.startFullDataExtractAsync();

        InOrder inOrder = inOrder(blobManager, statusHelper);

        inOrder.verify(blobManager, times(1)).uploadFileAndWaitForCompletion(JSON_FILE_PATH , WAITING_TIME_MS , SLEEPING_TIME_MS);
        inOrder.verify(statusHelper, times(1)).setExtractionStatus(COMPLETED);
    }

}