package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.LanguageDescription;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.marksandspencer.dataextract.testutils.ProductHierarchyFlatNodesFactory.NODE_DESC_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyFlatNodesFactory.NODE_ID_BASE;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

//TODO: this is the same test for the same factory class that is used in webservice (as ProductHierarchyTreeFactoryTest). Ideally they should be extracted to a common place and reused. But at least they should be maintained together.
/**
 * Not a usual approach to test a test utility but its implementation was complex enough that some additional tests were needed to verify correctness and the related tests left in the codebase
 * for future reuse.
 */
public class ProductHierarchyFlatNodesFactoryTest {

    @Test
    public void createIds_rightNumber() {
        createIdsAssertNumber(1, 3, 1, 1);
        createIdsAssertNumber(1, 3, 2, 8);
        createIdsAssertNumber(1, 3, 3, 27);


        createIdsAssertNumber(1, 7, 1, 1);
        createIdsAssertNumber(1, 7, 2, 128);
        createIdsAssertNumber(1, 7, 3, 2187);
    }

    private void createIdsAssertNumber(int topLevel, int depth, int breadth, int expectedNumberOfLeaves) {
        List<String[]> ids = ProductHierarchyFlatNodesFactory.createIds(topLevel, depth, breadth);
        assertEquals(expectedNumberOfLeaves, ids.size());
        int expectedIdArrayLengthPerLeaf = depth + 1;
        ids.forEach(idsa -> assertEquals(expectedIdArrayLengthPerLeaf, idsa.length));
    }

    @Test
    @SuppressWarnings("checkstyle:MultipleStringLiterals")
    public void createIds_rightValue_breadth_1() {
        int topLevel = 1;
        int depth = 3;
        int breadth = 1;

        String[][] expectedIds = {{"_1", "_1_1", "_1_1_1", "_1_1_1_1"}};
        createIdsAssertValues(topLevel, depth, breadth, expectedIds);
    }

    @Test
    @SuppressWarnings("checkstyle:MultipleStringLiterals")
    public void createIds_rightValue_breadth_3() {
        int topLevel = 1;
        int depth = 2;
        int breadth = 3;

        String[][] expectedIds = {
                {"_1", "_1_1", "_1_1_1"},
                {"_1", "_1_1", "_1_1_2"},
                {"_1", "_1_1", "_1_1_3"},
                {"_1", "_1_2", "_1_2_1"},
                {"_1", "_1_2", "_1_2_2"},
                {"_1", "_1_2", "_1_2_3"},
                {"_1", "_1_3", "_1_3_1"},
                {"_1", "_1_3", "_1_3_2"},
                {"_1", "_1_3", "_1_3_3"}
        };
        createIdsAssertValues(topLevel, depth, breadth, expectedIds);
    }

    private void createIdsAssertValues(int topLevel, int depth, int breadth, String[][] expectedIds) {
        List<String[]> ids = ProductHierarchyFlatNodesFactory.createIds(topLevel, depth, breadth);

        assertEquals(expectedIds.length, ids.size());

        for (int index = 0; index < ids.size(); index++) {
            assertArrayEquals(expectedIds[index], ids.get(index));
        }
    }

    @Test
    @SuppressWarnings("checkstyle:MultipleStringLiterals")
    public void buildTree() {
        int topLevel = 1;
        int depth = 2;
        int breadth = 2;

        List<ProductHierarchyNode> productHierarchyNodes = ProductHierarchyFlatNodesFactory.buildTree(topLevel, depth  , breadth);

        List<ProductHierarchyNode> expectedNodes = new ArrayList<>();
        expectedNodes.add(createNode(null, null, "_1"));

        expectedNodes.add(createNode("_1", null, "_1_1"));
        expectedNodes.add(createNode("_1", null, "_1_2"));

        expectedNodes.add(createNode("_1", "_1_1", "_1_1_1"));
        expectedNodes.add(createNode("_1", "_1_1", "_1_1_2"));
        expectedNodes.add(createNode("_1", "_1_2", "_1_2_1"));
        expectedNodes.add(createNode("_1", "_1_2", "_1_2_2"));

        assertEquals(expectedNodes, productHierarchyNodes);
    }

    private ProductHierarchyNode createNode(String idParent1, String idParent2, String idNode) {
        List<NodeData> parents = new ArrayList<>();
        String baseNodeLevel;
        if (idParent1 != null && idParent2 != null) {
            parents.add(new NodeData(NODE_ID_BASE + idParent2, "02", NODE_DESC_BASE + idParent2,
                    Arrays.asList(new LanguageDescription(NODE_DESC_BASE + idParent2, "EN"))));
            parents.add(new NodeData(NODE_ID_BASE + idParent1, "01", NODE_DESC_BASE + idParent1,
                    Arrays.asList(new LanguageDescription(NODE_DESC_BASE + idParent1, "EN"))));
            baseNodeLevel = "03";
        } else if (idParent1 != null) {
            parents.add(new NodeData(NODE_ID_BASE + idParent1, "01", NODE_DESC_BASE + idParent1,
                    Arrays.asList(new LanguageDescription(NODE_DESC_BASE + idParent1, "EN"))));
            baseNodeLevel = "02";
        } else {
            baseNodeLevel = "01";
        }

        ProductHierarchyNode node =  new ProductHierarchyNode(NODE_ID_BASE + idNode, baseNodeLevel, NODE_DESC_BASE + idNode,
                Arrays.asList(new LanguageDescription(NODE_DESC_BASE + idNode, "EN")), parents, "03".equals(baseNodeLevel));

        return node;
    }

    @Test
    public void buildFullTree() {
        List<ProductHierarchyNode> fullTree = ProductHierarchyFlatNodesFactory.buildFullTree(2);
        assertEquals(255, fullTree.size());
    }

}
