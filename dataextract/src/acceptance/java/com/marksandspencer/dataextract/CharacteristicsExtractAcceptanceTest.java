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
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CharacteristicsExtractAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = CharacteristicsExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/producthierarchy/v1/characteristics/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-node-characteristics.schema.json";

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

    private List<NodeCharacteristics> testEntities = new ArrayList<>();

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

    private static final String NODE_ID_1 = "testNodeId1";
    private static final String NODE_ID_2 = "testNodeId2";
    private static final String NODE_ID_3 = "testNodeId3";
    private static final String NODE_ID_4 = "testNodeId4";
    private static final String NODE_ID_5 = "testNodeId5";
    private static final String NODE_ID_6 = "testNodeId6";
    private static final String NODE_ID_7 = "testNodeId7";
    private static final String NODE_ID_8 = "testNodeId8";
    private static final String NODE_ID_9 = "testNodeId9";
    private static final String NODE_ID_10 = "testNodeId10";
    private static final String NODE_ID_11 = "testNodeId11";
    private static final String NODE_ID_12 = "testNodeId12";
    private static final String NODE_ID_13 = "testNodeId13";
    private static final String NODE_ID_14 = "testNodeId14";
    private static final String NODE_ID_15 = "testNodeId15";
    private static final String NODE_ID_16 = "testNodeId16";
    private static final String NODE_ID_17 = "testNodeId17";
    private static final String NODE_ID_18 = "testNodeId18";
    private static final String NODE_ID_19 = "testNodeId19";
    private static final String NODE_ID_20 = "testNodeId20";
    private static final String NODE_ID_21 = "testNodeId21";
    private static final String NODE_ID_22 = "testNodeId22";

    @Override
    protected void createTestEntities() {
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNode());
        testEntities.add(NodeCharacteristicsDataFactory.createTestNodeWithWasteDiscountPercentageAndHospitalityIndicator());
        testEntities.add(NodeCharacteristicsDataFactory.createTestNodeWithVatTaxCode());
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_1));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_2));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_3));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_4));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_5));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_6));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_7));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_8));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_9));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_10));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_11));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_12));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_13));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_14));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_15));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_16));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_17));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_18));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_19));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_20));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_21));
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNodeWithNodeId(NODE_ID_22));
        testEntities.forEach(entity -> nodeCharacteristicsRepository.save(entity));

    }

    @Override
    protected void deleteTestEntities() {
        testEntities.forEach(entity -> nodeCharacteristicsRepository.deleteById(entity.getId()));

    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        NodeCharacteristics[] nodes =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(NodeCharacteristics[].class);

        assertThat(nodes.length, equalTo(testEntities.size()));

        List<NodeCharacteristics> extractedNodes = asList(nodes);
        testEntities.forEach(testEntity -> assertTrue(extractedNodes.contains(testEntity)));
    }

}
