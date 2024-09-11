package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.LanguageDescription;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeWithChildren;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.LEVELS;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.NODE_DESC_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.NODE_ID_BASE;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProductHierarchyTreeNodesFactoryTest {

    @Test
    public void buildFullTree() {
        List<NodeWithChildren> nodes = ProductHierarchyTreeNodesFactory.buildFullTree(3);

        int expectedSize = expectedSize(LEVELS.length - 1, 3);

        assertEquals(expectedSize, nodes.size());
    }

    @Test
    public void buildTree() {
        List<NodeWithChildren> nodes = ProductHierarchyTreeNodesFactory.buildTree(1, 2, 2);

        int expectedSize = expectedSize(2, 2);

        assertEquals(expectedSize, nodes.size());

        NodeWithChildren[] expectedNodes = {
                nodeWithChildren(1, "_1", children(child(2, "_1_1"), child(2, "_1_2"))),
                nodeWithChildren(2, "_1_1", children(child(3, "_1_1_1"), child(3, "_1_1_2"))),
                nodeWithChildren(2, "_1_2", children(child(3, "_1_2_1"), child(3, "_1_2_2"))),
                nodeWithChildren(3, "_1_1_1", children()),
                nodeWithChildren(3, "_1_1_2", children()),
                nodeWithChildren(3, "_1_2_1", children()),
                nodeWithChildren(3, "_1_2_2", children())
        };

        assertEquals(asList(expectedNodes), nodes);
    }

    private NodeWithChildren nodeWithChildren(int level, String id, List<NodeData> children) {
        return new NodeWithChildren(
                node(level, id),
                children
        );
    }

    private List<NodeData> children(NodeData... children) {
        return asList(children);
    }

    private NodeData child(int level, String id) {
        return node(level, id);
    }

    private NodeData node(int level, String id) {
        return new NodeData(
                NODE_ID_BASE + id,
                LEVELS[level - 1].getCode(),
                NODE_DESC_BASE + id,
                Arrays.asList(new LanguageDescription(NODE_DESC_BASE + id, "EN"))
        );
    }

    private int expectedSize(int depth, int breadth) {
        return IntStream.rangeClosed(0, depth).map(i -> Double.valueOf(Math.pow(breadth, i)).intValue()).sum();
    }

}