package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.HierarchyExtractConfig;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import com.marksandspencer.dataextract.testdata.ProductHierarchyFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;

import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class HierarchyExtractAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = HierarchyExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/producthierarchy/v1/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-nodes-with-parents.schema.json";

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Value("${storage.blob.resourceContext.productHierarchyExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.productHierarchyExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    @Value("${storage.blob.resourceContext.productHierarchyExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.productHierarchyExtract.blobName}")
    private String blobName;

    private ProductHierarchyNode testEntity;

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected URI getBaseUrl() {
        return productHierarchyConfig.getEndpoint();
    }

    @Override
    protected String getResourceUrlHead() {
        return RESOURCE_URL_HEAD + "/" + containerName + "/" + blobName;
    }

    @Override
    protected String getExtractContentSchemaJson() {
        return EXTRACT_CONTENT_SCHEMA_JSON;
    }

    @Override
    protected int getExtractInterval() {
        return extractInterval;
    }

    @Override
    protected int getEstimatedTimeToCreateInSec() {
        return estimatedTimeToCreateInSec;
    }

    @Override
    protected void createTestEntities() {
        testEntity = ProductHierarchyFactory.createDefaultTestNode();
        productHierarchyRepository.save(testEntity);
    }

    @Override
    protected void deleteTestEntities() {
        productHierarchyRepository.delete(testEntity.getValue());
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        ProductHierarchyNode[] nodes =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(ProductHierarchyNode[].class);

        assertThat(nodes.length, greaterThanOrEqualTo(1));
        assertTrue((asList(nodes).contains(testEntity)));
    }
}
