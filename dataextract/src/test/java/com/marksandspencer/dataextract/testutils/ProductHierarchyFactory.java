package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;

import java.util.ArrayList;
import java.util.List;

public class ProductHierarchyFactory {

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

    public static ProductHierarchyNode createDefaultTestNode() {

        List<NodeData> parents = new ArrayList<>(7);
        addParentNode(parents, RANGE_VALUE_1, LEVEL_RANGE, RANGE_DESCRIPTION_1);
        addParentNode(parents, SUBCATEGORY_VALUE_1, LEVEL_SUB_CATEGORY, SUBCATEGORY_DESCRIPTION_1);
        addParentNode(parents, DEPARTMENT_VALUE_1, LEVEL_DEPARTMENT, DEPARTMENT_DESCRIPTION_1);
        addParentNode(parents, DEPARTMENT_GROUP_VALUE_1, LEVEL_DEPARTMENT_GROUP, DEPARTMENT_GROUP_DESCRIPTION_1);
        addParentNode(parents, BUSINESS_UNIT_VALUE_1, LEVEL_BUSINESS_UNIT, BUSINESS_UNIT_DESCRIPTION_1);
        addParentNode(parents, BUSINESS_GROUP_VALUE_1, LEVEL_BUSINESS_GROUP, BUSINESS_GROUP_DESCRIPTION_1);
        addParentNode(parents, ORGANISATION_VALUE_1, LEVEL_ORGANISATION, ORGANISATION_DESCRIPTION_1);

        ProductHierarchyNode testNode = new ProductHierarchyNode(ITEM_VALUE_1, LEVEL_ITEM, ITEM_DESCRIPTION_1, parents);

        return testNode;
    }

    private static void addParentNode(final List<NodeData> parents, final String value, final String level, final String description) {
        NodeData parentNode = new NodeData(value, level, description);
        parents.add(parentNode);
    }

}
