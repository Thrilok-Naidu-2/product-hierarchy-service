package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.HierarchyExtractConfig;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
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

public class HierarchyExtractAcceptanceTest extends BaseExtractAcceptanceTests {

    private static final String EXTRACT_NAME = HierarchyExtractConfig.EXTRACT_STATUS_RECORD_NAME;

    private static final String DATA_EXTRACT_PATH = "/api/producthierarchy/v1/dataextract";

    private static final String RESOURCE_URL_HEAD = "https://devdataextractblob.blob.core.windows.net/producthierarchyextracts/productHierarchy.json";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/blob/hierarchy/nodes-with-parents.schema.json";

    private static final String LEVEL_ORGANISATION = "01";

    private static final String LEVEL_BUSINESS_GROUP = "02";

    private static final String LEVEL_BUSINESS_UNIT = "03";

    private static final String LEVEL_DEPARTMENT_GROUP = "04";

    private static final String LEVEL_DEPARTMENT = "05";

    private static final String LEVEL_SUB_CATEGORY = "06";

    private static final String LEVEL_RANGE = "07";

    private static final String LEVEL_ITEM = "08";

    private static final String RANGE_VALUE_1 = "testRangeValue1";

    private static final String RANGE_DESCRIPTION_1 = "testRangeDescription1";

    private static final String SUBCATEGORY_VALUE_1 = "testSubcategoryValue1";

    private static final String SUBCATEGORY_DESCRIPTION_1 = "testSubcategoryDescription1";

    private static final String DEPARTMENT_VALUE_1 = "testDepartmentValue1";

    private static final String DEPARTMENT_DESCRIPTION_1 = "testDepartmentDescription1";

    private static final String DEPARTMENT_GROUP_VALUE_1 = "testDepartmentGroupValue1";

    private static final String DEPARTMENT_GROUP_DESCRIPTION_1 = "testDepartmentGroupDescription1";

    private static final String BUSINESS_UNIT_VALUE_1 = "testBusinessUnitValue1";

    private static final String BUSINESS_UNIT_DESCRIPTION_1 = "testBusinessUnitDescription1";

    private static final String BUSINESS_GROUP_VALUE_1 = "testBusinessGroupValue1";

    private static final String BUSINESS_GROUP_DESCRIPTION_1 = "testBusinessGroupDescription1";

    private static final String ORGANISATION_VALUE_1 = "testOrganisationValue1";

    private static final String ORGANISATION_DESCRIPTION_1 = "testOrganisationDescription1";

    private static final String ITEM_VALUE_1 = "testItemValue1";

    private static final String ITEM_DESCRIPTION_1 = "testItemDescription1";

    @Autowired
    private ProductHierarchyConfig productHierarchyConfig;

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Value("${storage.blob.resourceContext.productHierarchyExtract.extractInterval}")
    private int extractInterval;

    @Value("${storage.blob.resourceContext.productHierarchyExtract.estimatedTimeToCreateInSec}")
    private int estimatedTimeToCreateInSec;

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
        List<NodeData> parents = new ArrayList<>(7);
        addParentNode(parents, RANGE_VALUE_1, LEVEL_RANGE, RANGE_DESCRIPTION_1);
        addParentNode(parents, SUBCATEGORY_VALUE_1, LEVEL_SUB_CATEGORY, SUBCATEGORY_DESCRIPTION_1);
        addParentNode(parents, DEPARTMENT_VALUE_1, LEVEL_DEPARTMENT, DEPARTMENT_DESCRIPTION_1);
        addParentNode(parents, DEPARTMENT_GROUP_VALUE_1, LEVEL_DEPARTMENT_GROUP, DEPARTMENT_GROUP_DESCRIPTION_1);
        addParentNode(parents, BUSINESS_UNIT_VALUE_1, LEVEL_BUSINESS_UNIT, BUSINESS_UNIT_DESCRIPTION_1);
        addParentNode(parents, BUSINESS_GROUP_VALUE_1, LEVEL_BUSINESS_GROUP, BUSINESS_GROUP_DESCRIPTION_1);
        addParentNode(parents, ORGANISATION_VALUE_1, LEVEL_ORGANISATION, ORGANISATION_DESCRIPTION_1);

        testEntity = new ProductHierarchyNode(ITEM_VALUE_1, LEVEL_ITEM, ITEM_DESCRIPTION_1, parents);

        productHierarchyRepository.save(testEntity);
    }

    private void addParentNode(final List<NodeData> parents, final String value, final String level, final String description) {
        NodeData parentNode = new NodeData(value, level, description);
        parents.add(parentNode);
    }

    @Override
    protected void deleteTestEntity() {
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
