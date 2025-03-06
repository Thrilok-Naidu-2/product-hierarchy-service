package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.utils.blob.CloudBlobService;
import com.marksandspencer.utils.blob.StorageAccountAuthentication;
import com.marksandspencer.utils.blob.StorageAccountConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BlobStorageConfig {

    @Bean
    public StorageAccountConfig storageAccountConfig(@Value("${storage.blob.account.defaultEndPointProtocol}") final String defaultEndPoint,
                                               @Value("${storage.blob.account.accountName}") final String accountName,
                                               @Value("${storage.blob.account.endPointSuffix}") final String endPointSuffix) {
        return new StorageAccountConfig(defaultEndPoint, accountName, endPointSuffix);
    }

    @Bean
    public StorageAccountAuthentication storageAccountAuthentication(StorageAccountConfig storageAccountConfig) {
        return new StorageAccountAuthentication(storageAccountConfig);
    }

    @Bean
    public CloudBlobService cloudBlobService(StorageAccountAuthentication storageAccountAuthentication) {
        return new CloudBlobService(storageAccountAuthentication);
    }

}
