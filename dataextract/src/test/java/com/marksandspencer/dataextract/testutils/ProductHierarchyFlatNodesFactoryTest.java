package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.LanguageDescription;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.marksandspencer.dataextract.testutils.ProductHierarchyFlatNodesFactory.NODE_DESC_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyFlatNodesFactory.NODE_ID_BASE;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

//TODO: this is the same test for the same factory class that is used in webservice (as ProductHierarchyTreeFactoryTest). Ideally they should be extracted to a common place and reused. But at least they should be maintained together.
/**
 * Not a usual approach to test a test utility but its implementation was complex enough that some additional tests were needed to verify correctness and the related tests left in the codebase
 * for future reuse.
 */
public class ProductHierarchyFlatNodesFactoryTest {

    public static final String LEVEL_1 = "01";

    public static final String LEVEL_2 = "02";

    public static final String LEVEL_3 = "03";

    @Test
    public void createIds_rightNumber() {
        createIdsAssertNumber(1, 3, 1, 4);
        createIdsAssertNumber(1, 3, 2, 15);
        createIdsAssertNumber(1, 3, 3, 40);

        createIdsAssertNumber(1, 7, 1, 8);
        createIdsAssertNumber(1, 7, 2, 255);
        createIdsAssertNumber(1, 7, 3, 3280);
    }

    private void createIdsAssertNumber(int topLevel, int depth, int breadth, int expectedNumberOfLeaves) {
        List<String[]> ids = ProductHierarchyFlatNodesFactory.createIds(topLevel, depth, breadth);
        assertEquals(expectedNumberOfLeaves, ids.size());
    }

    @Test
    @SuppressWarnings("checkstyle:MultipleStringLiterals")
    public void createIds_rightValue_breadth_1() {
        int topLevel = 1;
        int depth = 3;
        int breadth = 1;

        String[][] expectedIds = {{"_1"}, {"_1", "_1_1"}, {"_1", "_1_1", "_1_1_1"}, {"_1", "_1_1", "_1_1_1", "_1_1_1_1"}};
        createIdsAssertValues(topLevel, depth, breadth, expectedIds);
    }

    @Test
    @SuppressWarnings("checkstyle:MultipleStringLiterals")
    public void createIds_rightValue_breadth_3() {
        int topLevel = 1;
        int depth = 2;
        int breadth = 3;

        String[][] expectedIds = {
                {"_1"},
                {"_1", "_1_1"},
                {"_1", "_1_2"},
                {"_1", "_1_3"},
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
        final List<ProductHierarchyNode> productHierarchyNodes = ProductHierarchyFlatNodesFactory.buildTree(topLevel, depth, breadth);

        List<ProductHierarchyNode> expectedNodes = new ArrayList<>();
        expectedNodes.add(createNode("_1"));
        expectedNodes.add(createNode("_1", "_1_1"));
        expectedNodes.add(createNode("_1", "_1_2"));
        expectedNodes.add(createNode("_1", "_1_1", "_1_1_1"));
        expectedNodes.add(createNode("_1", "_1_1", "_1_1_2"));
        expectedNodes.add(createNode("_1", "_1_2", "_1_2_1"));
        expectedNodes.add(createNode("_1", "_1_2", "_1_2_2"));

        assertEquals(expectedNodes, productHierarchyNodes);
    }

    @Test
    @SuppressWarnings("checkstyle:MultipleStringLiterals")
    public void buildTreeWithNonBaseLeafNodes() {
        int topLevel = 1;
        int depth = 2;
        int breadth = 2;
        final List<ProductHierarchyNode> productHierarchyNodes = ProductHierarchyFlatNodesFactory.buildTreeWithNonBaseLeafNodes(topLevel, depth, breadth);

        List<ProductHierarchyNode> expectedNodes = new ArrayList<>();
        expectedNodes.add(createNode("_1"));
        expectedNodes.add(createNode("_1", "_1_1"));
        expectedNodes.add(createNode("_1", "_1_2"));
        expectedNodes.add(createNode("_1", "_1_1", "_1_1_1"));
        expectedNodes.add(createNode("_1", "_1_1", "_1_1_2"));
        expectedNodes.get(2).setLeafNode(true);

        assertEquals(expectedNodes, productHierarchyNodes);
    }

    private ProductHierarchyNode createNode(String idParent1, String idParent2, String idNode) {
        List<NodeData> parents = new ArrayList<>();
        parents.add(createNodeData(idParent2, LEVEL_2));
        parents.add(createNodeData(idParent1, LEVEL_1));
        return createBaseNode(idNode, LEVEL_3, parents);
    }

    private ProductHierarchyNode createNode(String idParent1, String idNode) {
        List<NodeData> parents = new ArrayList<>();
        parents.add(createNodeData(idParent1, LEVEL_1));
        return createBaseNode(idNode, LEVEL_2, parents);
    }

    private ProductHierarchyNode createNode(String idNode) {
        List<NodeData> parents = new ArrayList<>();
        return createBaseNode(idNode, LEVEL_1, parents);
    }

    private NodeData createNodeData(String nodeValue, String nodeLevel) {
        return new NodeData(NODE_ID_BASE + nodeValue, nodeLevel, NODE_DESC_BASE + nodeValue,
                Arrays.asList(new LanguageDescription(NODE_DESC_BASE + nodeValue, "EN")));
    }

    private ProductHierarchyNode createBaseNode(String nodeValue, String nodeLevel, List<NodeData> parents) {
        return new ProductHierarchyNode(NODE_ID_BASE + nodeValue, nodeLevel, NODE_DESC_BASE + nodeValue,
                Arrays.asList(new LanguageDescription(NODE_DESC_BASE + nodeValue, "EN")), parents, isLeafNode(nodeLevel));
    }

    private boolean isLeafNode(String nodeLevel) {
        return LEVEL_3.equals(nodeLevel);
    }

    @Test
    public void buildFullTreeWithNonBaseLeafNodes() {
        List<ProductHierarchyNode> fullTree = ProductHierarchyFlatNodesFactory.buildFullTreeWithNonBaseLeafNodes(2);
        assertEquals(253, fullTree.size());
    }

    @Test
    public void buildFullTree() {
        List<ProductHierarchyNode> fullTree = ProductHierarchyFlatNodesFactory.buildFullTree(2);
        assertEquals(255, fullTree.size());
    }

}
