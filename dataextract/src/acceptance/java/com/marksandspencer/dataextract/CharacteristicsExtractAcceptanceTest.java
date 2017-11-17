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

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNull;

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

    @Override
    protected void createTestEntities() {
        testEntities.add(NodeCharacteristicsDataFactory.createDefaultTestNode());
        testEntities.add(NodeCharacteristicsDataFactory. createTestNodeWithWasteDiscountPercentage());
        testEntities.forEach(entity -> nodeCharacteristicsRepository.save(entity));

    }

    @Override
    protected void deleteTestEntities() {
        testEntities.forEach(entity -> nodeCharacteristicsRepository.delete(entity.getId()));

    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        NodeCharacteristics[] nodes =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(NodeCharacteristics[].class);

        assertTrue((asList(nodes).contains(testEntities.get(0))));
        assertTrue((asList(nodes).contains(testEntities.get(1))));

        List<NodeCharacteristics> nodeList = asList(nodes).stream().filter(x  -> x.getId().equals("testNodeId1") || x.getId().equals("testNodeId2")).collect(toList());
        assertNodeCharacteristicValues(nodeList);
    }

    private void assertNodeCharacteristicValues(List<NodeCharacteristics> nodeList) {

        for (NodeCharacteristics node : nodeList) {

            if (node.getId().equals("testNodeId1")) {
                assertTrue(!node.getStaffDiscount());
                assertTrue(!node.getGiftReceipt());
                assertNull(node.getWasteDiscountPerc());
            } else if (node.getId().equals("testNodeId2")) {
                assertTrue(node.getStaffDiscount());
                assertTrue(node.getGiftReceipt());
                assertTrue(node.getWasteDiscountPerc().equals("50"));
            }
        }

    }

}
