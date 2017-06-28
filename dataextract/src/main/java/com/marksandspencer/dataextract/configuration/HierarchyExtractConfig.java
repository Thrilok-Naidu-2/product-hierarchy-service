package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;
import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HierarchyExtractConfig {

    @Bean(name = "productHierarchyBlobContext")
    public BlobContext productHierarchyBlobContext(@Value("${storage.blob.resourceContext.productHierarchyExtract.blobName}") final String blobName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyExtract.storageAccessPolicyName}") final String storageAccessPolicyName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyExtract.containerName}") final String containerName,
                                                   @Value("${storage.blob.resourceContext.productHierarchyExtract.extractInterval}") final int extractInterval) {
        return new BlobContext(blobName, storageAccessPolicyName, containerName, extractInterval);
    }

    @Bean
    public BlobManager productHierarchyBlobManager(CloudBlobService cloudBlobService, BlobContext productHierarchyBlobContext) {
        return new BlobManager(cloudBlobService, productHierarchyBlobContext);
    }

}
