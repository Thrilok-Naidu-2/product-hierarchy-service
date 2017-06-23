package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Component
public class ExtractUtility {

    private static final String JSON_FILE_NAME = "producthierarchy.json";

    @Value("${java.io.tmpdir}")
    private String tempDir;

    public String createJsonFile(final List<ProductHierarchyNode> productHierarchyNodes) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        final File tempFile = new File(tempDir, JSON_FILE_NAME);

        mapper.writeValue(tempFile, productHierarchyNodes);

        return tempFile.getAbsolutePath();
    }
}
