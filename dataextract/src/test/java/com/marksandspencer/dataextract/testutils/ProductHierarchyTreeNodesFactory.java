package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeWithChildren;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.DEFAULT_DEPTH;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.DEFAULT_TOP_LEVEL;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.LEVELS;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.NODE_DESC_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.NODE_ID_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.createNodeData;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.isLeaf;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProductHierarchyTreeNodesFactory {

    public static List<NodeWithChildren> buildFullTree(int breadth) {

        return buildTree(DEFAULT_TOP_LEVEL, DEFAULT_DEPTH, breadth);
    }

    public static List<NodeWithChildren> buildTree(int topLevel, int depth, int breadth) {
        assertTrue(topLevel >= 1 && topLevel <= LEVELS.length - 1);
        assertTrue((topLevel + depth) <= LEVELS.length);

        List<NodeWithChildren> nodes = new ArrayList<>();

        buildNodes(1, topLevel, depth, breadth, NODE_ID_BASE, NODE_DESC_BASE, nodes);

        sort(nodes);

        return nodes;
    }

    private static void buildNodes(int currentIndex, int currentLevel, int depth, int breadth, String parentId, String parentDesc, List<NodeWithChildren> nodes) {

        List<NodeData> children = new ArrayList<>();

        NodeWithChildren node = new NodeWithChildren(
                createNodeData(currentIndex, currentLevel, parentId, parentDesc),
                children
        );

        if (!isLeaf(currentLevel, depth)) {
            for (int i = 1; i <= breadth; i++) {
                children.add(createNodeData(i, currentLevel + 1, node.getValue(), node.getDescription()));
                buildNodes(i, currentLevel + 1, depth, breadth, node.getValue(), node.getDescription(), nodes);
            }
        }

        nodes.add(node);
    }

    private static void sort(List<NodeWithChildren> nodes) {
        nodes.sort(Comparator.comparing(NodeWithChildren::getLevel).thenComparing(NodeWithChildren::getValue));
        nodes.stream().forEach(node -> node.getChildren().sort(Comparator.comparing(NodeData::getValue)));
    }

}
