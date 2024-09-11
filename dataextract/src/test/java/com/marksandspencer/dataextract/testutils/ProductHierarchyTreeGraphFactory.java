package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.NodeWithChildReferences;

import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.DEFAULT_DEPTH;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.DEFAULT_TOP_LEVEL;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.LEVELS;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.NODE_DESC_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.NODE_ID_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.createNodeData;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.isLeaf;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProductHierarchyTreeGraphFactory {

    public static NodeWithChildReferences buildFullTree(int breadth) {
        return buildTree(DEFAULT_TOP_LEVEL, DEFAULT_DEPTH, breadth);
    }

    public static NodeWithChildReferences buildTree(int topLevel, int depth, int breadth) {
        assertTrue(topLevel >= 1 && topLevel <= LEVELS.length - 1);
        assertTrue((topLevel + depth) <= LEVELS.length);

        return buildNodes(1, topLevel, depth, breadth, NODE_ID_BASE, NODE_DESC_BASE);
    }

    private static NodeWithChildReferences buildNodes(int currentIndex, int currentLevel, int depth, int breadth, String parentId, String parentDesc) {

        List<NodeWithChildReferences> children = !isLeaf(currentLevel, depth) ? new ArrayList<>() : null;

        NodeWithChildReferences node = new NodeWithChildReferences(
                createNodeData(currentIndex, currentLevel, parentId, parentDesc),
                children
        );

        if (!isLeaf(currentLevel, depth)) {
            for (int i = 1; i <= breadth; i++) {
                children.add(buildNodes(i, currentLevel + 1, depth, breadth, node.getValue(), node.getDescription()));
            }
        }

        return node;
    }

    public static NodeWithChildReferences buildTreeWithNonBaseLeafNodes(int topLevel, int depth, int breadth) {
        NodeWithChildReferences nodes = buildTree(topLevel, depth, breadth);

        NodeWithChildReferences nonBaseLeafNode = getNonBaseLeafNode(nodes, breadth - 1);

        nonBaseLeafNode.setChildren(null);

        return nodes;
    }

    private static NodeWithChildReferences getNonBaseLeafNode(NodeWithChildReferences nodes, int childIndex) {
        if (nodes.getChildren().get(0).getChildren() == null) {
            return nodes;
        } else {
            return getNonBaseLeafNode(nodes.getChildren().get(childIndex), childIndex);
        }
    }

    public static NodeWithChildReferences buildFullTreeWithNonBaseLeafNodes(int breadth) {
        return buildTreeWithNonBaseLeafNodes(DEFAULT_TOP_LEVEL, DEFAULT_DEPTH, breadth);
    }
}
