package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.CommonResponseBuilder;
import com.marksandspencer.dataextract.domain.characteristics.NodeCharacteristics;
import com.marksandspencer.dataextract.helper.CommonExtractUtility;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.NodeCharacteristicsRepository;
import com.marksandspencer.dataextract.service.CommonDataExtractService;
import com.marksandspencer.dataextract.service.CommonDataExtractStatusHelper;
import com.marksandspencer.dataextract.service.FullDataExtractorAsync;
import com.marksandspencer.dataextract.service.impl.CommonDataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CharacteristicsExtractConfig {

    private static final String TEMP_JSON_FILE_NAME = "nodeCharacteristics.json";

    //This is a global name that needs to be unique across all services.
    private static final String EXTRACT_STATUS_RECORD_NAME = "productHierarchyNodeCharacteristics";

    @Bean
    public BlobContext nodeCharacteristicsBlobContext(
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.blobName}") final String blobName,
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.containerName}") final String containerName,
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, extractInterval);
    }

    @Bean
    public BlobManager nodeCharacteristicsBlobManager(CloudBlobService cloudBlobService, BlobContext nodeCharacteristicsBlobContext) {
        return new BlobManager(cloudBlobService, nodeCharacteristicsBlobContext);
    }

    @Bean
    public CommonExtractUtility nodeCharacteristicsExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
        return new CommonExtractUtility(tempDir, TEMP_JSON_FILE_NAME);
    }

    @Bean
    public CommonDataExtractStatusHelper nodeCharacteristicsDataExtractStatusHelper(
            @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.extractInterval}") int extractInterval,
            DataExtractStatusRepository dataExtractStatusRepository,
            ExtractTimeUtils timeUtils) {

        return new CommonDataExtractStatusHelper(dataExtractStatusRepository, timeUtils, extractInterval, EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public FullDataExtractorAsync<NodeCharacteristics, String>  nodeCharacteristicsDataExtractorAsync(
            NodeCharacteristicsRepository repository,
            BlobManager nodeCharacteristicsBlobManager,
            CommonExtractUtility nodeCharacteristicsExtractUtility,
            CommonDataExtractStatusHelper nodeCharacteristicsDataExtractStatusHelper) {
        return new FullDataExtractorAsync<>(repository, nodeCharacteristicsBlobManager, nodeCharacteristicsExtractUtility, nodeCharacteristicsDataExtractStatusHelper);
    }

    @Bean
    public CommonDataExtractService nodeCharacteristicsDataExtractService(
            CommonDataExtractStatusHelper nodeCharacteristicsDataExtractStatusHelper,
            FullDataExtractorAsync nodeCharacteristicsDataExtractorAsync) {
        return new CommonDataExtractServiceImpl(nodeCharacteristicsDataExtractStatusHelper, nodeCharacteristicsDataExtractorAsync);
    }

    @Bean
    public CommonResponseBuilder nodeCharacteristicsResponseBuilder(ExtractTimeUtils extractTimeUtils, BlobManager nodeCharacteristicsBlobManager) {
        return new CommonResponseBuilder(extractTimeUtils, nodeCharacteristicsBlobManager);
    }



}
