package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.util.List;


public class ExtractUtility {

    public static String createJsonFile(final List<ProductHierarchyNode> productHierarchyNodes) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        final String producthierarchyJson = mapper.writer().withDefaultPrettyPrinter().writeValueAsString(productHierarchyNodes);

        final File tempFile = new File("producthierarchy.json");

        final FileOutputStream tempFileOutputStream = new FileOutputStream(tempFile);
        final BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(tempFileOutputStream, 1024);
        final OutputStreamWriter writerOutputStream = new OutputStreamWriter(bufferedOutputStream, "UTF-8");


        final ObjectWriter objectWriter = mapper.writer();
        objectWriter.writeValue(writerOutputStream, producthierarchyJson);
        return tempFile.getName();

    }
}
