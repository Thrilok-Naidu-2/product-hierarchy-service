package com.marksandspencer.producthierarchy.testutils;

import com.marksandspencer.producthierarchy.domain.LanguageDescription;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.Arrays.asList;

public class ProductHierarchyFactory {

    private static final String DEPARTMENT_LEVEL = "05";

    private static final String ITEM_LEVEL = "08";

    private static final String ITEM_VALUE_DEFAULT = "G8-T3542V";

    private static final String ITEM_DESCRIPTION_DEFAULT = "2 Packet Bedset";

    private static final List<LanguageDescription> ITEM_DESCRIPTIONS_DEFAULT = Arrays.asList(new LanguageDescription("2 Packet Bedset", "EN"));

    private static final String DEPARTMENT_VALUE_DEFAULT = "G5-T35";

    private static final String DEPARTMENT_DESCRIPTION_DEFAULT = "Bedding";

    private static final List<LanguageDescription> DEPARTMENT_DESCRIPTIONS_DEFAULT = Arrays.asList(new LanguageDescription("Bedding", "EN"));

    private static final String ITEM_VALUE_TEST_BASE = "ItemValue";

    private static final String ITEM_DESCRIPTION_TEST_BASE = "ItemDescription";

    private static final String DEPARTMENT_VALUE_TEST_BASE = "DepartmentValue";

    private static final String DEPARTMENT_DESCRIPTION_TEST_BASE = "DepartmentDescription";

    public static ProductHierarchyNode createDefaultItemWithDepartment() {

        final NodeData department = createDefaultDepartmentData();

        return new ProductHierarchyNode(ITEM_VALUE_DEFAULT, ITEM_LEVEL, ITEM_DESCRIPTION_DEFAULT, ITEM_DESCRIPTIONS_DEFAULT, asList(department));
    }

    public static NodeData createDefaultDepartmentData() {
        return new NodeData(DEPARTMENT_VALUE_DEFAULT, DEPARTMENT_LEVEL, DEPARTMENT_DESCRIPTION_DEFAULT, DEPARTMENT_DESCRIPTIONS_DEFAULT);
    }

    public static ProductHierarchyNode createDefaultTestItemWithDepartment() {

        return createTestItemWithDepartment(0, 0);
    }

    public static List<ProductHierarchyNode> createNumberOfTestItemsForSameDepartment(final int numberOfItems, final int departmentIndex) {

        final List<ProductHierarchyNode> results = new ArrayList<>(numberOfItems);

        for (int itemIndex = 0; itemIndex < numberOfItems; itemIndex++) {
            results.add(createTestItemWithDepartment(itemIndex, departmentIndex));
        }

        return results;
    }

    public static ProductHierarchyNode createTestItemWithDepartment(final int itemIndex, final int departmentIndex) {

        final NodeData department = createTestDepartmentData(departmentIndex);

        return new ProductHierarchyNode(
                indexed(ITEM_VALUE_TEST_BASE, departmentIndex, itemIndex),
                ITEM_LEVEL,
                indexed(ITEM_DESCRIPTION_TEST_BASE, departmentIndex, itemIndex),
                Arrays.asList(new LanguageDescription(ITEM_DESCRIPTION_TEST_BASE + "_" + departmentIndex + "_" + itemIndex, "EN")),
                asList(department));
    }

    public static NodeData createTestDepartmentData(final int index) {
        return new NodeData(DEPARTMENT_VALUE_TEST_BASE + index, DEPARTMENT_LEVEL, DEPARTMENT_DESCRIPTION_TEST_BASE + index,
                Arrays.asList(new LanguageDescription(DEPARTMENT_DESCRIPTION_TEST_BASE + index, "EN")));
    }

    public static NodeWithParent createNodeWithParentFor(final ProductHierarchyNode node) {

        if (node.getParents().size() != 1) {
            throw new IllegalArgumentException("This operation can accept only nodes with a single parent atm.");
        }

        final NodeWithParent nodeWithParent = new NodeWithParent(node, node.getParents().get(0));

        return nodeWithParent;
    }

    public static NodeWithChildren createNodeWithChildrenFor(final ProductHierarchyNode node) {

        if (node.getParents().size() != 1) {
            throw new IllegalArgumentException("This operation can accept only nodes with a single parent atm.");
        }

        final Page<NodeData> pagedChildren = new PageImpl<NodeData>(asList(new NodeData(node)));

        final NodeWithChildren nodeWithParent = new NodeWithChildren(node.getParents().get(0), pagedChildren);

        return nodeWithParent;
    }

    private static String indexed(final String value, final int parentIndex, final int selfIndex) {
        return value + "_" + parentIndex + "_" + selfIndex;
    }


}
