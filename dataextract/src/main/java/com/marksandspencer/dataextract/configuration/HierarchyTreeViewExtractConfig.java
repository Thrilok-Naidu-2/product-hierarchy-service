package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.controller.ResponseBuilder;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.NodeWithChildren;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;
import com.marksandspencer.dataextract.transformation.FlatToTreeTransformer;
import com.marksandspencer.dataextract.service.impl.DataExtractServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class HierarchyTreeViewExtractConfig {

    private static final String TEMP_JSON_FILE_NAME = "productHierarchyTreeView.json";

    //This is a global name that needs to be unique across all services.
    public static final String EXTRACT_STATUS_RECORD_NAME = "productHierarchyTreeView";

    @Bean
    public BlobContext productHierarchyTreeViewBlobContext(@Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.blobName}") final String blobName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.containerName}") final String containerName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(extractInterval));
    }

    private int getAccessPolicyDuration(int extractInterval) {
        //We keep the access policy valid longer than the extract interval to avoid access problems due to system clock differences
        return extractInterval + 1;
    }

    @Bean
    public BlobManager productHierarchyTreeViewBlobManager(CloudBlobService cloudBlobService, BlobContext productHierarchyTreeViewBlobContext) {
        return new BlobManager(cloudBlobService, productHierarchyTreeViewBlobContext);
    }

    @Bean
    public ExtractUtility productHierarchyTreeViewExtractUtility(@Value("${java.io.tmpdir}") String tempDir) {
        return new ExtractUtility(tempDir, TEMP_JSON_FILE_NAME);
    }

    @Bean
    public ExtractTimeUtils productHierarchyTreeViewExtractTimeUtils(
            @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.extractInterval}") int extractInterval,
            @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.estimatedTimeToCreateInSec}") int estimatedTimeToCreateInSec) {
        return new ExtractTimeUtils(extractInterval, estimatedTimeToCreateInSec);
    }

    @Bean
    public DataExtractStatusHelper productHierarchyTreeViewDataExtractStatusHelper(
            DataExtractStatusRepository dataExtractStatusRepository,
            ExtractTimeUtils productHierarchyTreeViewExtractTimeUtils) {

        return new DataExtractStatusHelper(dataExtractStatusRepository, productHierarchyTreeViewExtractTimeUtils, EXTRACT_STATUS_RECORD_NAME);
    }

    @Bean
    public DataExtractorAsync<ProductHierarchyNode, List<NodeWithChildren>> productHierarchyTreeViewDataExtractorAsync(
            ProductHierarchyRepository repository,
            BlobManager productHierarchyTreeViewBlobManager,
            ExtractUtility productHierarchyTreeViewExtractUtility,
            DataExtractStatusHelper productHierarchyTreeViewDataExtractStatusHelper,
            FlatToTreeTransformer flatToTreeTransformer) {
        return new DataExtractorAsync<>(repository, productHierarchyTreeViewBlobManager, productHierarchyTreeViewExtractUtility, productHierarchyTreeViewDataExtractStatusHelper, flatToTreeTransformer);
    }

    @Bean
    public DataExtractService productHierarchyTreeViewDataExtractService(
            DataExtractStatusHelper productHierarchyTreeViewDataExtractStatusHelper,
            DataExtractorAsync productHierarchyTreeViewDataExtractorAsync) {
        return new DataExtractServiceImpl(productHierarchyTreeViewDataExtractStatusHelper, productHierarchyTreeViewDataExtractorAsync);
    }

    @Bean
    public ResponseBuilder productHierarchyTreeViewResponseBuilder(ExtractTimeUtils productHierarchyTreeViewExtractTimeUtils, BlobManager productHierarchyTreeViewBlobManager) {
        return new ResponseBuilder(productHierarchyTreeViewExtractTimeUtils, productHierarchyTreeViewBlobManager);
    }

}
