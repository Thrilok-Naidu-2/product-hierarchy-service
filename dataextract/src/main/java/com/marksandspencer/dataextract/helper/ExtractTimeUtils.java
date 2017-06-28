package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class ExtractTimeUtils {

    @Value("${storage.blob.resourceContext.productHierarchyExtract.extractInterval}")
    private int extractInterval;

    private final ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    public ExtractTimeUtils(final ProductHierarchyConfig productHierarchyConfig) {
        this.productHierarchyConfig = productHierarchyConfig;
    }

    public Instant getCurrentTime() {
        return Instant.now();
    }

    public Instant getExpectedTime(final Instant startedAt) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(productHierarchyConfig.getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS);
    }

    public Instant getExpiryTime(final Instant createdAt) {
        if (createdAt == null) {
            return null;
        }

        return createdAt.plus(extractInterval, ChronoUnit.HOURS);
    }

}
