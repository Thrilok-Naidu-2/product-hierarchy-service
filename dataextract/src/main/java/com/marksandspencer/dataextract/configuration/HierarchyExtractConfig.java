package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class HierarchyExtractConfig {

    private static final String TEMP_JSON_FILE_NAME = "producthierarchy.json";

    //This is a global name that needs to be unique across all services.
    public static final String EXTRACT_STATUS_RECORD_NAME = "producthierarchy";

    @Bean
    public BlobContext productHierarchyBlobContext(@Value("${storage.blob.resourceContext.productHierarchyExtract.blobName}") final String blobName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyExtract.containerName}") final String containerName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyExtract.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
        return extractInterval + 1;
    }

    @Bean
    public BlobManager productHierarchyBlobManager(CloudBlobService cloudBlobService, BlobContext productHierarchyBlobContext) {
        return new BlobManager(cloudBlobService, productHierarchyBlobContext);
    }

    @Bean
    public ExtractUtility productHierarchyExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
        return new ExtractUtility(tempDir, TEMP_JSON_FILE_NAME);
    }

    @Bean
    public ExtractTimeUtils productHierarchyExtractTimeUtils(
            @Value("${storage.blob.resourceContext.productHierarchyExtract.extractInterval}") int extractInterval,
            @Value("${storage.blob.resourceContext.productHierarchyExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec) {
        return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec);
    }

    @Bean
    public DataExtractStatusHelper productHierarchyDataExtractStatusHelper(
            DataExtractStatusRepository dataExtractStatusRepository,
            ExtractTimeUtils productHierarchyExtractTimeUtils) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, productHierarchyExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public DataExtractorAsync<ProductHierarchyNode, List<ProductHierarchyNode>> productHierarchyDataExtractorAsync(
            ProductHierarchyRepository repository,
            BlobManager productHierarchyBlobManager,
            ExtractUtility productHierarchyExtractUtility,
            DataExtractStatusHelper productHierarchyDataExtractStatusHelper) {
        return new DataExtractorAsync<>(repository, productHierarchyBlobManager, productHierarchyExtractUtility, productHierarchyDataExtractStatusHelper);
    }

    @Bean
    public DataExtractService productHierarchyDataExtractService(
            DataExtractStatusHelper productHierarchyDataExtractStatusHelper,
            DataExtractorAsync productHierarchyDataExtractorAsync) {
        return new DataExtractServiceImpl(productHierarchyDataExtractStatusHelper, productHierarchyDataExtractorAsync);
    }

    @Bean
    public ResponseBuilder productHierarchyResponseBuilder(ExtractTimeUtils productHierarchyExtractTimeUtils, BlobManager productHierarchyBlobManager) {
        return new ResponseBuilder(productHierarchyExtractTimeUtils, productHierarchyBlobManager);
    }

}
