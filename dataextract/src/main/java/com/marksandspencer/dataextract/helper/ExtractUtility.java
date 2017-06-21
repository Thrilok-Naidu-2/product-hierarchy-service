package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class ExtractUtility {

    private static final String JSON_FILE_NAME = "producthierarchy.json";

    @Value("${blob.extractInterval}")
    private int extractInterval;

    @Value("${java.io.tmpdir}")
    private String tempDir;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    public String createJsonFile(final List<ProductHierarchyNode> productHierarchyNodes) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        final File tempFile = new File(tempDir, JSON_FILE_NAME);

        mapper.writeValue(tempFile, productHierarchyNodes);

        return tempFile.getAbsolutePath();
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
