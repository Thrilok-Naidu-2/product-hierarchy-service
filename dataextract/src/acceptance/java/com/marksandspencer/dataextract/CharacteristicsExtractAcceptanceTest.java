package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.CharacteristicsExtractConfig;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.characteristics.NodeCharacteristics;
import com.marksandspencer.dataextract.repository.NodeCharacteristicsRepository;
import com.marksandspencer.dataextract.testdata.NodeCharacteristicsDataFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;

import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class CharacteristicsExtractAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = CharacteristicsExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/producthierarchy/v1/characteristics/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/blob/characteristics/node-characteristics.schema.json";

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private NodeCharacteristicsRepository nodeCharacteristicsRepository;

    @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.blobName}")
    private String blobName;

    private NodeCharacteristics testEntity;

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
    protected void createTestEntity() {
        testEntity = NodeCharacteristicsDataFactory.createDefaultTestNode();
        nodeCharacteristicsRepository.save(testEntity);
    }

    @Override
    protected void deleteTestEntity() {
        nodeCharacteristicsRepository.delete(testEntity.getId());
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        NodeCharacteristics[] nodes =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(NodeCharacteristics[].class);

        assertThat(nodes.length, greaterThanOrEqualTo(1));
        assertTrue((asList(nodes).contains(testEntity)));
    }

}
