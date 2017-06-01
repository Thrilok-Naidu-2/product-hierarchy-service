package com.marksandspencer.producthierarchy.testutils;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;

import java.util.ArrayList;
import java.util.List;

import static java.util.Arrays.asList;

public class ProductHierarchyFactory {

    public static final String DEPARTMENT_LEVEL = "05";

    public static final String ITEM_LEVEL = "08";

    public static final String ITEM_VALUE_DEFAULT = "T3542V";

    public static final String ITEM_DESCTIPTION_DEFAULT = "2 Packet Bedset";

    public static final String DEPARTMENT_VALUE_DEFAULT = "T35";

    public static final String DEPARTMENT_DESCRIPTION_DEFAULT = "Bedding";

    public static final String ITEM_VALUE_TEST_BASE = "ItemValue";

    public static final String ITEM_DESCTIPTION_TEST_BASE = "ItemDescription";

    public static final String DEPARTMENT_VALUE_TEST_BASE = "DepartmentValue";

    public static final String DEPARTMENT_DESCRIPTION_TEST_BASE = "DepartmentDescription";

    public static ProductHierarchyNode createDefaultItemWithDepartment() {

        final NodeData department = createDefaultDepartmentData();

        return new ProductHierarchyNode(ITEM_VALUE_DEFAULT, ITEM_LEVEL, ITEM_DESCTIPTION_DEFAULT, asList(department));
    }

    public static NodeData createDefaultDepartmentData() {
        return new NodeData(DEPARTMENT_VALUE_DEFAULT, DEPARTMENT_LEVEL, DEPARTMENT_DESCRIPTION_DEFAULT);
    }

    public static ProductHierarchyNode createDefaultTestItemWithDepartment() {

        return createTestItemWithDepartment(0);
    }

    public static List<ProductHierarchyNode> createNumberOfTestItemsWithDepartment(final int number) {

        final List<ProductHierarchyNode> results = new ArrayList<>(number);

        for (int i = 0; i < number; i++) {
            results.add(createTestItemWithDepartment(i));
        }

        return results;
    }


    public static ProductHierarchyNode createTestItemWithDepartment(final int index) {

        final NodeData department = createTestDepartmentData(index);

        return new ProductHierarchyNode(ITEM_VALUE_TEST_BASE + index, ITEM_LEVEL, ITEM_DESCTIPTION_TEST_BASE + index, asList(department));
    }

    public static NodeData createTestDepartmentData(final int index) {
        return new NodeData(DEPARTMENT_VALUE_TEST_BASE + index, DEPARTMENT_LEVEL, DEPARTMENT_DESCRIPTION_TEST_BASE + index);
    }


}
