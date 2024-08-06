package com.marksandspencer.dataextract.transformation;

import com.marksandspencer.dataextract.domain.LanguageDescription;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeWithChildReferences;
import com.marksandspencer.dataextract.domain.NodeWithChildren;
import com.marksandspencer.dataextract.testutils.ProductHierarchyTreeGraphFactory;
import com.marksandspencer.dataextract.testutils.ProductHierarchyTreeNodesFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TreeStitcherTest {

    private static final String LEVEL_1 = "01";

    private static final String LEVEL_2 = "02";

    private static final String LEVEL_3 = "03";

    private static final String VALUE_1 = "value_1";

    private static final String VALUE_1_1 = "value_1_1";

    private static final String VALUE_1_1_1 = "value_1_1_1";

    private static final String VALUE_1_1_2 = "value_1_1_2";

    private static final String VALUE_1_2 = "value_1_2";

    private static final String VALUE_1_3 = "value_1_3";

    private static final String VALUE_1_2_1 = "value_1_2_1";

    private static final String DESCRIPTION_1 = "description_1";

    private static final String DESCRIPTION_1_1 = "description_1_1";

    private static final String DESCRIPTION_1_1_1 = "description_1_1_1";

    private static final String DESCRIPTION_1_1_2 = "description_1_1_2";

    private static final String DESCRIPTION_1_2 = "description_1_2";

    private static final String DESCRIPTION_1_2_1 = "description_1_2_1";

    private static final String DESCRIPTION_1_3 = "description_1_3";

    private static final String DEFAULT_LANGUAGE = "EN";

    private static final List<LanguageDescription> DESCRIPTIONS_1 = asList(new LanguageDescription(DESCRIPTION_1, DEFAULT_LANGUAGE));

    private static final List<LanguageDescription> DESCRIPTIONS_1_1 = asList(new LanguageDescription(DESCRIPTION_1_1, DEFAULT_LANGUAGE));

    private static final List<LanguageDescription> DESCRIPTIONS_1_1_1 = asList(new LanguageDescription(DESCRIPTION_1_1_1, DEFAULT_LANGUAGE));

    private static final List<LanguageDescription> DESCRIPTIONS_1_1_2 = asList(new LanguageDescription(DESCRIPTION_1_1_2, DEFAULT_LANGUAGE));

    private static final List<LanguageDescription> DESCRIPTIONS_1_2 = asList(new LanguageDescription(DESCRIPTION_1_2, DEFAULT_LANGUAGE));

    private static final List<LanguageDescription> DESCRIPTIONS_1_2_1 = asList(new LanguageDescription(DESCRIPTION_1_2_1, DEFAULT_LANGUAGE));

    private static final List<LanguageDescription> DESCRIPTIONS_1_3 = asList(new LanguageDescription(DESCRIPTION_1_3, DEFAULT_LANGUAGE));

    private static final int BREADTH_OF_TEST_TREE = 4;

    private TreeStitcher treeStitcher = new TreeStitcher();

    @Test
    public void topNodeShouldBeProvided() {
        NodeWithChildren topNode = null;
        List<NodeWithChildren> allNodes = emptyList();

        assertThrows(Exception.class, () -> treeStitcher.stitchTree(topNode, allNodes));
    }

    @Test
    public void nodeListShouldBeProvided() {
        NodeWithChildren topNode = treeNode_1();
        List<NodeWithChildren> allNodes = null;

        assertThrows(Exception.class, () -> treeStitcher.stitchTree(topNode, allNodes));
    }

    @Test
    public void shouldCreateTopNodeWithoutChildren_noOtherNodes() {
        NodeWithChildren topNode = treeNode_1();
        List<NodeWithChildren> allNodes = emptyList();

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1();

        assertEquals(expectedTree, tree);
    }

    @Test
    public void shouldCreateTopNodeWithoutChildren_otherChildrenProvided() {
        NodeWithChildren topNode = treeNode_1();
        List<NodeWithChildren> allNodes = asList(
                topNode,
                treeNode_1_1(),
                treeNode_1_2()
        );

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1();

        assertEquals(expectedTree, tree);
    }

    @Test
    public void shouldCreateTopNodeWithChildren_childrenNotProvided() {
        NodeWithChildren topNode = treeNode_1(
                childNode_1_1(),
                childNode_1_2()
        );
        List<NodeWithChildren> allNodes = emptyList();

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1();

        assertEquals(expectedTree, tree);
        //Logs an ERROR that is not asserted here
    }

    @Test
    public void shouldCreateTopNodeWithChildren_notAllChildrenProvided() {
        NodeWithChildren topNode = treeNode_1(
                childNode_1_1(),
                childNode_1_2()
        );
        List<NodeWithChildren> allNodes = asList(
                topNode,
                treeNode_1_2(),
                treeNode_1_3()
        );

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1(
                stitchedNode_1_2()
        );

        assertEquals(expectedTree, tree);
    }

    @Test
    public void shouldCreateTopNodeWithChildren_allChildrenProvided() {
        NodeWithChildren topNode = treeNode_1(
                childNode_1_1(),
                childNode_1_2()
        );
        List<NodeWithChildren> allNodes = asList(
                topNode,
                treeNode_1_1(),
                treeNode_1_2()
        );

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1(
                stitchedNode_1_1(),
                stitchedNode_1_2()
        );

        assertEquals(expectedTree, tree);
    }

    @Test
    public void shouldCreateSingleBranch() {
        NodeWithChildren topNode = treeNode_1(
                childNode_1_1()
        );
        List<NodeWithChildren> allNodes = asList(
                topNode,
                treeNode_1_1(
                        childNode_1_1_1()
                ),
                treeNode_1_1_1()
        );

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1(
                stitchedNode_1_1(
                        stitchedNode_1_1_1()
                )
        );

        assertEquals(expectedTree, tree);
    }

    @Test
    public void shouldCreateTreeForMixedCases() {
        NodeWithChildren topNode = treeNode_1(
                childNode_1_1(),
                childNode_1_2(),
                childNode_1_3()
        );
        List<NodeWithChildren> allNodes = asList(
                topNode,
                treeNode_1_1(
                        childNode_1_1_1(),
                        childNode_1_1_2()
                ),
                treeNode_1_2(
                        childNode_1_2_1()
                ),
                treeNode_1_3(),
                treeNode_1_1_1(),
                treeNode_1_1_2(),
                treeNode_1_2_1()
        );

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1(
                stitchedNode_1_1(
                        stitchedNode_1_1_1(),
                        stitchedNode_1_1_2()
                ),
                stitchedNode_1_2(
                        stitchedNode_1_2_1()
                ),
                stitchedNode_1_3()
        );

        assertEquals(expectedTree, tree);
    }

    @Test
    public void orderOfProvidedNodesDoesNotMatter() {
        NodeWithChildren topNode = treeNode_1(
                childNode_1_1(),
                childNode_1_2()
        );
        List<NodeWithChildren> allNodes = asList(
                treeNode_1_1_1(),
                treeNode_1_2(),
                topNode,
                treeNode_1_1(
                        childNode_1_1_1(),
                        childNode_1_1_2()
                ),
                treeNode_1_1_2()
        );

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1(
                stitchedNode_1_1(
                        stitchedNode_1_1_1(),
                        stitchedNode_1_1_2()
                ),
                stitchedNode_1_2(
                )
        );

        assertEquals(expectedTree, tree);
    }

    @Test
    public void shouldFollowTheOrderOfProvidedChildren() {
        NodeWithChildren topNode = treeNode_1(
                childNode_1_2(),
                childNode_1_1()
        );
        List<NodeWithChildren> allNodes = asList(
                treeNode_1_1_1(),
                treeNode_1_2(),
                topNode,
                treeNode_1_1(
                        childNode_1_1_2(),
                        childNode_1_1_1()
                ),
                treeNode_1_1_2()
        );

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1(
                stitchedNode_1_2(
                ),
                stitchedNode_1_1(
                        stitchedNode_1_1_2(),
                        stitchedNode_1_1_1()
                )
        );

        assertEquals(expectedTree, tree);
    }

    /**
     * This is not requirement, more just tests that the algorithm is not sensitive for this case.
     * This test should be changed if a requirement is arising that it should be there.
     */
    @Test
    public void topNodeDoesNotNeedToBeInTheProvidedList() {
        NodeWithChildren topNode = treeNode_1(
                childNode_1_1(),
                childNode_1_2()
        );
        List<NodeWithChildren> allNodes = asList(
                treeNode_1_1(),
                treeNode_1_2()
        );

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = stitchedNode_1(
                stitchedNode_1_1(),
                stitchedNode_1_2()
        );

        assertEquals(expectedTree, tree);
    }

    @Test
    public void stitchingBiggerTree() {
        List<NodeWithChildren> allNodes = ProductHierarchyTreeNodesFactory.buildFullTree(BREADTH_OF_TEST_TREE);
        NodeWithChildren topNode = allNodes.get(0);

        NodeWithChildReferences tree = treeStitcher.stitchTree(topNode, allNodes);

        NodeWithChildReferences expectedTree = ProductHierarchyTreeGraphFactory.buildFullTree(BREADTH_OF_TEST_TREE);

        assertEquals(expectedTree, tree);
    }

    private NodeData childNode_1_1() {
        return new NodeData(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1, DESCRIPTIONS_1_1);
    }

    private NodeData childNode_1_2() {
        return new NodeData(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2, DESCRIPTIONS_1_2);
    }

    private NodeData childNode_1_3() {
        return new NodeData(VALUE_1_3, LEVEL_2, DESCRIPTION_1_3, DESCRIPTIONS_1_3);
    }

    private NodeData childNode_1_1_1() {
        return new NodeData(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1, DESCRIPTIONS_1_1_1);
    }

    private NodeData childNode_1_1_2() {
        return new NodeData(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2, DESCRIPTIONS_1_1_2);
    }

    private NodeData childNode_1_2_1() {
        return new NodeData(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1, DESCRIPTIONS_1_2_1);
    }

    private NodeWithChildren treeNode_1(NodeData... children) {
        return new NodeWithChildren(VALUE_1, LEVEL_1, DESCRIPTION_1, DESCRIPTIONS_1, asList(children));
    }

    private NodeWithChildren treeNode_1_1(NodeData... children) {
        return new NodeWithChildren(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1, DESCRIPTIONS_1_1, asList(children));
    }

    private NodeWithChildren treeNode_1_2(NodeData... children) {
        return new NodeWithChildren(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2, DESCRIPTIONS_1_2, asList(children));
    }

    private NodeWithChildren treeNode_1_3(NodeData... children) {
        return new NodeWithChildren(VALUE_1_3, LEVEL_2, DESCRIPTION_1_3, DESCRIPTIONS_1_3, asList(children));
    }

    private NodeWithChildren treeNode_1_1_1() {
        return new NodeWithChildren(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1, DESCRIPTIONS_1_1_1, emptyList());
    }

    private NodeWithChildren treeNode_1_1_2() {
        return new NodeWithChildren(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2, DESCRIPTIONS_1_1_2, emptyList());
    }

    private NodeWithChildren treeNode_1_2_1() {
        return new NodeWithChildren(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1, DESCRIPTIONS_1_2_1, emptyList());
    }

    private NodeWithChildReferences stitchedNode_1(NodeWithChildReferences... children) {
        return new NodeWithChildReferences(VALUE_1, LEVEL_1, DESCRIPTION_1, DESCRIPTIONS_1, children.length > 0 ? asList(children) : null);
    }

    private NodeWithChildReferences stitchedNode_1_1(NodeWithChildReferences... children) {
        return new NodeWithChildReferences(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1, DESCRIPTIONS_1_1, children.length > 0 ? asList(children) : null);
    }

    private NodeWithChildReferences stitchedNode_1_2(NodeWithChildReferences... children) {
        return new NodeWithChildReferences(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2, DESCRIPTIONS_1_2, children.length > 0 ? asList(children) : null);
    }

    private NodeWithChildReferences stitchedNode_1_3(NodeWithChildReferences... children) {
        return new NodeWithChildReferences(VALUE_1_3, LEVEL_2, DESCRIPTION_1_3, DESCRIPTIONS_1_3, children.length > 0 ? asList(children) : null);
    }

    private NodeWithChildReferences stitchedNode_1_1_1() {
        return new NodeWithChildReferences(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1, DESCRIPTIONS_1_1_1, null);
    }

    private NodeWithChildReferences stitchedNode_1_1_2() {
        return new NodeWithChildReferences(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2, DESCRIPTIONS_1_1_2, null);
    }

    private NodeWithChildReferences stitchedNode_1_2_1() {
        return new NodeWithChildReferences(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1, DESCRIPTIONS_1_2_1, null);
    }

}