package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import com.marksandspencer.dataextract.testutils.ProductHierarchyFactory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.marksandspencer.dataextract.configuration.Constant.EXTRACT_NAME;
import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static java.util.Arrays.asList;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractServiceTest {

    private static final int  EXTRACT_INTERVAL = 8;

    private static final String JSON_FILE_PATH = "jsonFilePath";

    @Mock
    private DataExtractStatusRepository dataExtractStatusRepository;

    @Mock
    private DataExtractStatus dataExtractStatus;

    @Mock
    private ProductHierarchyRepository productHierarchyRepository;

    @Mock
    private CloudBlobService cloudBlobService;

    @Mock
    private ExtractUtility extractUtility;

    @InjectMocks
    private DataExtractServiceImpl dataExtractService;

    private List<ProductHierarchyNode> productHierarchyList;

    @Before
    public void setup() {
        setField(dataExtractService, "extractInterval", EXTRACT_INTERVAL);

        productHierarchyList = asList(ProductHierarchyFactory.createDefaultTestNode());

        when(extractUtility.getCurrentTime()).thenReturn(Instant.now());
    }

    @Test
    public void extractData() throws IOException {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);
        when(productHierarchyRepository.findAll()).thenReturn(productHierarchyList);
        when(extractUtility.createJsonFile(productHierarchyList)).thenReturn(JSON_FILE_PATH);

        dataExtractService.extractData();

        InOrder inOrder = inOrder(dataExtractStatus, dataExtractStatusRepository, cloudBlobService);

        inOrder.verify(dataExtractStatus, times(1)).setExtractStatus(STARTED);
        inOrder.verify(dataExtractStatus, times(1)).setExtractTime(any(Instant.class));
        inOrder.verify(dataExtractStatusRepository, times(1)).save(dataExtractStatus);
        inOrder.verify(cloudBlobService, times(1)).uploadDataExtract(JSON_FILE_PATH);
        inOrder.verify(dataExtractStatus, times(1)).setExtractStatus(COMPLETED);
        inOrder.verify(dataExtractStatus, times(1)).setExtractTime(any(Instant.class));
        inOrder.verify(dataExtractStatusRepository, times(1)).save(dataExtractStatus);
    }

    @Test
    public void shouldSetStatusFailedIfThereIsException() throws IOException {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);
        when(productHierarchyRepository.findAll()).thenThrow(new IllegalArgumentException("Test exception"));

        try {
            dataExtractService.extractData();
            Assert.fail("Should receive exception.");
        } catch (NoExtractCreatedException e) {
            //nop
        }

        InOrder inOrder = inOrder(dataExtractStatus, dataExtractStatusRepository);

        inOrder.verify(dataExtractStatus, times(1)).setExtractStatus(STARTED);
        inOrder.verify(dataExtractStatus, times(1)).setExtractTime(any(Instant.class));
        inOrder.verify(dataExtractStatusRepository, times(1)).save(dataExtractStatus);
        inOrder.verify(dataExtractStatus, times(1)).setExtractStatus(FAILED);
        inOrder.verify(dataExtractStatus, times(1)).setExtractTime(any(Instant.class));
        inOrder.verify(dataExtractStatusRepository, times(1)).save(dataExtractStatus);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), STARTED);
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);

        final boolean isRunning = dataExtractService.isDataExtractionRunning();

        assertTrue(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractCompleted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), COMPLETED);
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);

        final boolean isRunning = dataExtractService.isDataExtractionRunning();

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningBeforeFirstExtract() {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(null);

        final boolean isRunning = dataExtractService.isDataExtractionRunning();

        assertFalse(isRunning);
    }

    @Test
    public void shouldNeedNewExtractAtFirstTime() {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(null);

        final boolean needNewExtract = dataExtractService.needNewExtract();

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), FAILED);
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);

        final boolean needNewExtract = dataExtractService.needNewExtract();

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractHasExpired() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), COMPLETED);
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);

        final boolean needNewExtract = dataExtractService.needNewExtract();

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractWhenLastGeneratedExtractHasNotExpired() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), COMPLETED);
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);

        final boolean needNewExtract = dataExtractService.needNewExtract();

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfJustStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), STARTED);
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);

        final boolean needNewExtract = dataExtractService.needNewExtract();

        assertFalse(needNewExtract);
    }

    private Instant getExpiredTime() {
        return Instant.now().minus(EXTRACT_INTERVAL + 1, ChronoUnit.HOURS);
    }

    private Instant getNotExpiredTime() {
        return Instant.now().minus(EXTRACT_INTERVAL - 1, ChronoUnit.HOURS);
    }

}