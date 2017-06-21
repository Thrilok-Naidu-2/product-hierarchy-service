package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.helper.StatusChecker;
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
import java.util.List;

import static com.marksandspencer.dataextract.configuration.Constant.EXTRACT_NAME;
import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static java.util.Arrays.asList;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractServiceTest {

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

    @Mock
    private StatusChecker statusChecker;

    @InjectMocks
    private DataExtractServiceImpl dataExtractService;

    private List<ProductHierarchyNode> productHierarchyList;

    @Before
    public void setup() {
        productHierarchyList = asList(ProductHierarchyFactory.createDefaultTestNode());

        when(extractUtility.getCurrentTime()).thenReturn(Instant.now());
    }

    @Test
    public void startDataExtract() throws IOException {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);
        when(productHierarchyRepository.findAll()).thenReturn(productHierarchyList);
        when(extractUtility.createJsonFile(productHierarchyList)).thenReturn(JSON_FILE_PATH);

        dataExtractService.startDataExtract();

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
    public void shouldSetStatusFailedIfThereIsExceptionWhenExtractingData() throws IOException {
        when(dataExtractStatusRepository.findByExtractName(EXTRACT_NAME)).thenReturn(dataExtractStatus);
        when(productHierarchyRepository.findAll()).thenThrow(new IllegalArgumentException("Test exception"));

        try {
            dataExtractService.startDataExtractAsync();
            Assert.fail("Should receive exception.");
        } catch (NoExtractCreatedException e) {
            //nop
        }

        verify(dataExtractStatus, times(1)).setExtractStatus(FAILED);
        verify(dataExtractStatus, times(1)).setExtractTime(any(Instant.class));
        verify(dataExtractStatusRepository, times(1)).save(dataExtractStatus);
    }

}