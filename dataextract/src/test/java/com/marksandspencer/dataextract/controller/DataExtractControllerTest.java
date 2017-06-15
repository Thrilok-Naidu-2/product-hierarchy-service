package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static com.marksandspencer.dataextract.configuration.Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;
import static com.marksandspencer.dataextract.configuration.Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(MockitoJUnitRunner.class)
public class DataExtractControllerTest {

    private static final int HTTP_CODE_CREATED = 201;

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String PRODUCT_HIERARCHY_DATAEXTRACT_PATH = "/api/producthierarchy/v1/dataextract";

    private static final String SHARED_ACCESS_SIGNATURE = "https://devdataextractblob.blob.core.windows.net/productextractcontainer/product.csv?sig=C4gtKgjw3qsQM4FdiJYq7nagKuAm%2BNBqEYNVDfhmJnc%3D&sv=2016-05-31&si=productExtractSasPolicy&sr=b";

    private MockMvc mockMvc;

    @InjectMocks
    private DataExtractController mockDataExtractController;

    @Mock
    private DataExtractService mockDataExtractService;

    @Mock
    private CloudBlobService mockCloudBlobService;

    @Before
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(mockDataExtractController).build();
    }

    @Test
    public void shouldStartNewExtractionWhenExtractionNotRunningAndNeedForNewExtract() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.needNewExtract()).thenReturn(true);

        mockMvc
                .perform(get(PRODUCT_HIERARCHY_DATAEXTRACT_PATH))
                .andExpect(status().is(HTTP_CODE_ACCEPTED))
                .andExpect(content().string(DATA_EXTRACTION_HAS_STARTED_MESSAGE));

        verify(mockDataExtractService, times(1)).extractData();
    }

    @Test
    public void shouldOnlyNotifyAboutOngoingExtractionWhenExtractionIsRunningAndNeedNewExtract() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(true);
        when(mockDataExtractService.needNewExtract()).thenReturn(true);

        mockMvc
                .perform(get(PRODUCT_HIERARCHY_DATAEXTRACT_PATH))
                .andExpect(status().is(HTTP_CODE_ACCEPTED))
                .andExpect(content().string(DATA_EXTRACTION_NOT_COMPLETED_MESSAGE));

        verify(mockDataExtractService, never()).extractData();
    }

    @Test
    public void shouldOnlyNotifyAboutOngoingExtractionWhenExtractionIsRunningAndNoNeedForNewExtract() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(true);
        when(mockDataExtractService.needNewExtract()).thenReturn(false);

        mockMvc
                .perform(get(PRODUCT_HIERARCHY_DATAEXTRACT_PATH))
                .andExpect(status().is(HTTP_CODE_ACCEPTED))
                .andExpect(content().string(DATA_EXTRACTION_NOT_COMPLETED_MESSAGE));

        verify(mockDataExtractService, never()).extractData();
    }

    @Test
    public void shouldReturnSharedAccessSignatureWhenNoExtractionIsRunningAndNoNeedForNewExtract() throws Exception {
        when(mockDataExtractService.isDataExtractionRunning()).thenReturn(false);
        when(mockDataExtractService.needNewExtract()).thenReturn(false);
        when(mockCloudBlobService.getSharedAccessSignatureUriWithPolicy()).thenReturn(SHARED_ACCESS_SIGNATURE);

        mockMvc
                .perform(get(PRODUCT_HIERARCHY_DATAEXTRACT_PATH))
                .andExpect(status().is(HTTP_CODE_CREATED))
                .andExpect(content().string(SHARED_ACCESS_SIGNATURE));

        verify(mockDataExtractService, never()).extractData();
    }

}
