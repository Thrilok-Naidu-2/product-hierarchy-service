package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.characteristics.NodeCharacteristics;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.NodeCharacteristicsRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CharacteristicsExtractConfig {

    private static final String TEMP_JSON_FILE_NAME = "nodeCharacteristics.json";

    //This is a global name that needs to be unique across all services.
    public static final String EXTRACT_STATUS_RECORD_NAME = "productHierarchyNodeCharacteristics";

    @Bean
    public BlobContext nodeCharacteristicsBlobContext(
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.blobName}") final String blobName,
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.containerName}") final String containerName,
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
        return extractInterval + 1;
    }

    @Bean
    public BlobManager nodeCharacteristicsBlobManager(CloudBlobService cloudBlobService, BlobContext nodeCharacteristicsBlobContext) {
        return new BlobManager(cloudBlobService, nodeCharacteristicsBlobContext);
    }

    @Bean
    public ExtractUtility nodeCharacteristicsExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
        return new ExtractUtility(tempDir, TEMP_JSON_FILE_NAME);
    }

    @Bean
    public ExtractTimeUtils nodeCharacteristicsExtractTimeUtils(
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.extractInterval}") int extractInterval,
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec) {
        return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec);
    }

    @Bean
    public DataExtractStatusHelper nodeCharacteristicsDataExtractStatusHelper(
            DataExtractStatusRepository dataExtractStatusRepository,
            ExtractTimeUtils nodeCharacteristicsExtractTimeUtils) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, nodeCharacteristicsExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public DataExtractorAsync<NodeCharacteristics, List<NodeCharacteristics>> nodeCharacteristicsDataExtractorAsync(
            NodeCharacteristicsRepository repository,
            BlobManager nodeCharacteristicsBlobManager,
            ExtractUtility nodeCharacteristicsExtractUtility,
            DataExtractStatusHelper nodeCharacteristicsDataExtractStatusHelper) {
        return new DataExtractorAsync<>(repository, nodeCharacteristicsBlobManager, nodeCharacteristicsExtractUtility, nodeCharacteristicsDataExtractStatusHelper);
    }

    @Bean
    public DataExtractService nodeCharacteristicsDataExtractService(
            DataExtractStatusHelper nodeCharacteristicsDataExtractStatusHelper,
            DataExtractorAsync nodeCharacteristicsDataExtractorAsync) {
        return new DataExtractServiceImpl(nodeCharacteristicsDataExtractStatusHelper, nodeCharacteristicsDataExtractorAsync);
    }

    @Bean
    public ResponseBuilder nodeCharacteristicsResponseBuilder(ExtractTimeUtils nodeCharacteristicsExtractTimeUtils, BlobManager nodeCharacteristicsBlobManager) {
        return new ResponseBuilder(nodeCharacteristicsExtractTimeUtils, nodeCharacteristicsBlobManager);
    }

}
