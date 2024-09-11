package com.marksandspencer.dataextract.transformation;

import com.marksandspencer.dataextract.domain.LanguageDescription;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeWithChildReferences;
import com.marksandspencer.dataextract.domain.NodeWithChildren;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TreeBuilderTest {

    private static final String LEVEL_1 = "01";

    private static final String VALUE_1 = "value_1";

    private static final String DESCRIPTION_1 = "description_1";

    private static final List<LanguageDescription> DESCRIPTIONS_1 = Arrays.asList(new LanguageDescription(DESCRIPTION_1, "EN"));

    @Mock
    private FlatToTreeTransformer flatToTreeTransformer;

    @Mock
    private TreeStitcher treeStitcher;

    @Mock
    private List<ProductHierarchyNode> entities;

    @Mock
    private NodeWithChildReferences treeTopNodeMock;

    @InjectMocks
    TreeBuilder treeBuilder;

    @Test
    public void shouldReturnNullIfTopNodeNotFound() {

        when(flatToTreeTransformer.process(entities)).thenReturn(emptyList());

        NodeWithChildReferences treeTopNode = treeBuilder.process(entities);

        assertNull(treeTopNode);
    }

    @Test
    public void shouldReturnTreeIfTopNodeFound() {

        NodeWithChildren topNode = treeNode_1();

        List<NodeWithChildren> nodesWithChildren = asList(topNode);

        when(flatToTreeTransformer.process(entities)).thenReturn(nodesWithChildren);

        when(treeStitcher.stitchTree(topNode, nodesWithChildren)).thenReturn(treeTopNodeMock);

        NodeWithChildReferences treeTopNode = treeBuilder.process(entities);

        assertEquals(treeTopNodeMock, treeTopNode);
    }

    private NodeWithChildren treeNode_1(NodeData... children) {
        return new NodeWithChildren(VALUE_1, LEVEL_1, DESCRIPTION_1, DESCRIPTIONS_1, asList(children));
    }

}