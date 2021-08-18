package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.HierarchyTreeViewExtractConfig;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.NodeWithChildReferences;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import com.marksandspencer.dataextract.testutils.ProductHierarchyFlatNodesFactory;
import com.marksandspencer.dataextract.testutils.ProductHierarchyTreeGraphFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.net.URI;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

public class HierarchyTreeViewExtractAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = HierarchyTreeViewExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/producthierarchy/v1/dataextract/treeview";

    private static final String RESOURCE_URL_HEAD = "https://esecpdevdataextractblob.blob.core.windows.net";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/dataextract-tree.xschema.json";

    private static final int BREADTH_OF_TEST_TREE = 3;

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

    @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.productHierarchyTreeViewExtract.blobName}")
    private String blobName;

    private List<ProductHierarchyNode> testEntities;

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
        testEntities = ProductHierarchyFlatNodesFactory.buildFullTreeWithNonBaseLeafNodes(BREADTH_OF_TEST_TREE);
        productHierarchyRepository.saveAll(testEntities);
        assertThat(productHierarchyRepository.count(), equalTo((long) testEntities.size()));
    }

    @Override
    protected void deleteTestEntities() {
        productHierarchyRepository.deleteAll(testEntities);
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        NodeWithChildReferences tree =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(NodeWithChildReferences.class);

        NodeWithChildReferences expectedTree = ProductHierarchyTreeGraphFactory.buildFullTreeWithNonBaseLeafNodes(BREADTH_OF_TEST_TREE);

        assertThat(tree, equalTo(expectedTree));
    }

}
