package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.LanguageDescription;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeWithChildReferences;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.LEVELS;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.NODE_DESC_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTreeFactoryUtils.NODE_ID_BASE;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProductHierarchyTreeGraphFactoryTest {

    @Test
    public void buildTree() {
        NodeWithChildReferences tree = ProductHierarchyTreeGraphFactory.buildTree(1, 2, 2);

        NodeWithChildReferences expectedTree = node(1, "_1",
                children(
                        node(2, "_1_1",
                                children(
                                        node(3, "_1_1_1", children()),
                                        node(3, "_1_1_2", children())
                                )
                        ),
                        node(2, "_1_2",
                                children(
                                        node(3, "_1_2_1", children()),
                                        node(3, "_1_2_2", children())
                                )
                        )
                )
        );

        assertEquals(expectedTree, tree);
    }

    @Test
    public void buildTreeWithNonBaseLeafNodes() {
        NodeWithChildReferences tree = ProductHierarchyTreeGraphFactory.buildTreeWithNonBaseLeafNodes(1, 2, 2);

        NodeWithChildReferences expectedTree = node(1, "_1",
                children(
                        node(2, "_1_1",
                                children(
                                        node(3, "_1_1_1", children()),
                                        node(3, "_1_1_2", children())
                                )
                        ),
                        node(2, "_1_2", null)
                )
        );

        assertEquals(expectedTree, tree);
    }

    private List<NodeWithChildReferences> children(NodeWithChildReferences... children) {
        return children.length != 0 ? asList(children) : null;
    }

    private NodeWithChildReferences node(int level, String id, List<NodeWithChildReferences> children) {
        return new NodeWithChildReferences(
                node(level, id),
                children
        );
    }

    private NodeData node(int level, String id) {
        return new NodeData(
                NODE_ID_BASE + id,
                LEVELS[level - 1].getCode(),
                NODE_DESC_BASE + id,
                Arrays.asList(new LanguageDescription(NODE_DESC_BASE + id, "EN"))

        );
    }

}