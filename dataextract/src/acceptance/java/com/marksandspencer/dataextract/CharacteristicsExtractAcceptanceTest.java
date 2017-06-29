package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.CharacteristicsExtractConfig;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.characteristics.NodeAttribute;
import com.marksandspencer.dataextract.domain.characteristics.NodeCharacteristics;
import com.marksandspencer.dataextract.repository.NodeCharacteristicsRepository;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;

public class CharacteristicsExtractAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = CharacteristicsExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/producthierarchy/v1/characteristics/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net/producthierarchyextracts/nodeCharacteristics.json";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/characteristics/node-characteristics.schema.json";

    private static final String NODE_ID_1 = "testNodeId1";

    private static final String NODE_ATTR_GROUP_1_1 = "testNodeAttrGroup11";

    private static final String NODE_ATTR_NAME_1_1 = "testNodeAttrName11";

    private static final String NODE_ATTR_VALUE_1_1 = "testNodeAttrValue11";

    private static final String NODE_ATTR_GROUP_1_2 = "testNodeAttrGroup12";

    private static final String NODE_ATTR_NAME_1_2 = "testNodeAttrName12";

    private static final String NODE_ATTR_GROUP_1_3 = "testNodeAttrGroup13";

    private static final String NODE_ATTR_VALUE_1_3 = "testNodeAttrValue13";

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private NodeCharacteristicsRepository nodeCharacteristicsRepository;

    @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.nodeCharacteristicsExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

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
        return RESOURCE_URL_HEAD;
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
        List<NodeAttribute> attributes = new ArrayList<>(3);
        addAtribute(attributes, NODE_ATTR_GROUP_1_1, NODE_ATTR_NAME_1_1, NODE_ATTR_VALUE_1_1);
        addAtribute(attributes, NODE_ATTR_GROUP_1_2, NODE_ATTR_NAME_1_2, null);
        addAtribute(attributes, NODE_ATTR_GROUP_1_3, null, NODE_ATTR_VALUE_1_3);

        testEntity = new NodeCharacteristics(NODE_ID_1, attributes);

        nodeCharacteristicsRepository.save(testEntity);
    }

    private void addAtribute(List<NodeAttribute> attributes, String group, String name, String value) {
        NodeAttribute nodeAttribute = new NodeAttribute(group, name, value);
        attributes.add(nodeAttribute);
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
