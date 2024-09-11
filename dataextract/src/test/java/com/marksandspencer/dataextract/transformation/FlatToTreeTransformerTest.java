package com.marksandspencer.dataextract.transformation;

import com.marksandspencer.dataextract.domain.LanguageDescription;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeWithChildren;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.testutils.ProductHierarchyFlatNodesFactory;
import com.marksandspencer.dataextract.testutils.ProductHierarchyTreeNodesFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;
import java.util.stream.IntStream;

import static com.marksandspencer.dataextract.testutils.ProductHierarchyFlatNodesFactory.DEFAULT_DEPTH;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FlatToTreeTransformerTest {

    private FlatToTreeTransformer transformer;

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

    private static final String DESCRIPTION_1_3 = "description_1_3";

    private static final String DESCRIPTION_1_2_1 = "description_1_2_1";

    private static final int BREADTH_OF_TEST_TREE = 4;

    private static final String DEFAULT_LANGUAGE = "EN";

    @BeforeEach
    public void setUp() {
        transformer = new FlatToTreeTransformer();
    }

    @Test
    public void shouldNotCreateTreeNodesForNullFlatNode() {
        List<ProductHierarchyNode> flatNodes = null;

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        assertTrue(treeNodes.isEmpty());
    }

    @Test
    public void shouldNotCreateTreeNodesForNoFlatNode() {
        List<ProductHierarchyNode> flatNodes = emptyList();

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        assertTrue(treeNodes.isEmpty());
    }

    @Test
    public void shouldTransformSingleFlatNodeWithoutParent() {
        List<ProductHierarchyNode> flatNodes = asList(
                flatNode_1_1_1()
        );

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        List<NodeWithChildren> expectedTreeNodes = asList(
                treeNode_1_1_1()
        );

        assertResult(treeNodes, expectedTreeNodes);
    }

    @Test
    public void shouldCreateTreeNodesForSingleFlatNode() {
        List<ProductHierarchyNode> flatNodes = asList(
                flatNode_1_1_1(
                        parentNode_1_1(),
                        parentNode_1()
                )
        );

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        List<NodeWithChildren> expectedTreeNodes = asList(
                treeNode_1(
                        childNode_1_1()
                ),
                treeNode_1_1(
                        childNode_1_1_1()
                ),
                treeNode_1_1_1()
        );

        assertResult(treeNodes, expectedTreeNodes);
    }

    @Test
    public void shouldCreateTreeNodesForFlatNodesWithDifferentImmediateParent() {
        List<ProductHierarchyNode> flatNodes = asList(
                flatNode_1_1_1(
                        parentNode_1_1(),
                        parentNode_1()
                ),
                flatNode_1_2_1(
                        parentNode_1_2(),
                        parentNode_1()
                )
        );

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        List<NodeWithChildren> expectedTreeNodes = asList(
                treeNode_1(
                        childNode_1_1(),
                        childNode_1_2()
                ),
                treeNode_1_1(
                        childNode_1_1_1()
                ),
                treeNode_1_2(
                        childNode_1_2_1()
                ),
                treeNode_1_1_1(),
                treeNode_1_2_1()
        );

        assertResult(treeNodes, expectedTreeNodes);
    }

    @Test
    public void shouldCreateTreeNodesForFlatNodesWithCommonImmediateParent() {
        List<ProductHierarchyNode> flatNodes = asList(
                flatNode_1_1_1(
                        parentNode_1_1(),
                        parentNode_1()
                ),
                flatNode_1_1_2(
                        parentNode_1_1(),
                        parentNode_1()
                )
        );

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        List<NodeWithChildren> expectedTreeNodes = asList(
                treeNode_1(
                        childNode_1_1()
                ),
                treeNode_1_1(
                        childNode_1_1_1(),
                        childNode_1_1_2()
                ),
                treeNode_1_1_1(),
                treeNode_1_1_2()
        );

        assertResult(treeNodes, expectedTreeNodes);
    }

    @Test
    public void shouldCreateTreeNodesForFlatNodesWithNoChildrenAtLowerLevels() {
        List<ProductHierarchyNode> flatNodes = asList(
                flatNode_1_1_1(
                        parentNode_1_1(),
                        parentNode_1()
                ),
                flatNode_1_2(
                        parentNode_1()
                )
        );

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        List<NodeWithChildren> expectedTreeNodes = asList(
                treeNode_1(
                        childNode_1_1(),
                        childNode_1_2()
                ),
                treeNode_1_1(
                        childNode_1_1_1()
                ),
                treeNode_1_2(),
                treeNode_1_1_1()
        );

        assertResult(treeNodes, expectedTreeNodes);
    }

    @Test
    public void shouldCreateTreeNodesForAllTypesOfFlatNodes() {
        List<ProductHierarchyNode> flatNodes = asList(
                flatNode_1_1_1(
                        parentNode_1_1(),
                        parentNode_1()
                ),
                flatNode_1_1_2(
                        parentNode_1_1(),
                        parentNode_1()
                ),
                flatNode_1_2_1(
                        parentNode_1_2(),
                        parentNode_1()
                ),
                flatNode_1_3(
                        parentNode_1()
                )
        );

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        List<NodeWithChildren> expectedTreeNodes = asList(
                treeNode_1(
                        childNode_1_1(),
                        childNode_1_2(),
                        childNode_1_3()
                ),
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

        assertResult(treeNodes, expectedTreeNodes);
    }

    @Test
    public void transformingBiggerTree() {
        List<ProductHierarchyNode> flatNodes = ProductHierarchyFlatNodesFactory.buildFullTree(BREADTH_OF_TEST_TREE);

        List<NodeWithChildren> treeNodes = transformer.process(flatNodes);

        assertThat(treeNodes.size(), is(expectedSize(DEFAULT_DEPTH, BREADTH_OF_TEST_TREE)));

        List<NodeWithChildren> expectedNodes = ProductHierarchyTreeNodesFactory.buildFullTree(BREADTH_OF_TEST_TREE);

        assertThat(treeNodes, equalTo(expectedNodes));
    }

    private NodeData parentNode_1() {
        return new NodeData(VALUE_1, LEVEL_1, DESCRIPTION_1,
                descriptions(DESCRIPTION_1, DEFAULT_LANGUAGE));
    }

    private NodeData parentNode_1_1() {
        return new NodeData(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1,
                descriptions(DESCRIPTION_1_1, DEFAULT_LANGUAGE));
    }

    private NodeData parentNode_1_2() {
        return new NodeData(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2,
                descriptions(DESCRIPTION_1_2, DEFAULT_LANGUAGE));
    }

    private ProductHierarchyNode flatNode_1_1_1(NodeData... parents) {
        return new ProductHierarchyNode(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1,
                descriptions(DESCRIPTION_1_1_1, DEFAULT_LANGUAGE), asList(parents), true);
    }

    private ProductHierarchyNode flatNode_1_1_2(NodeData... parents) {
        return new ProductHierarchyNode(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2,
                descriptions(DESCRIPTION_1_1_2, DEFAULT_LANGUAGE), asList(parents), true);
    }

    private ProductHierarchyNode flatNode_1_2_1(NodeData... parents) {
        return new ProductHierarchyNode(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1,
                descriptions(DESCRIPTION_1_2_1, DEFAULT_LANGUAGE), asList(parents), true);
    }

    private ProductHierarchyNode flatNode_1_2(NodeData... parents) {
        return new ProductHierarchyNode(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2,
                descriptions(DESCRIPTION_1_2, DEFAULT_LANGUAGE), asList(parents), true);
    }

    private ProductHierarchyNode flatNode_1_3(NodeData... parents) {
        return new ProductHierarchyNode(VALUE_1_3, LEVEL_2, DESCRIPTION_1_3,
                descriptions(DESCRIPTION_1_3, DEFAULT_LANGUAGE), asList(parents), true);
    }

    private NodeData childNode_1_1() {
        return new NodeData(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1,
                descriptions(DESCRIPTION_1_1, DEFAULT_LANGUAGE));
    }

    private NodeData childNode_1_2() {
        return new NodeData(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2,
                descriptions(DESCRIPTION_1_2, DEFAULT_LANGUAGE));
    }

    private NodeData childNode_1_3() {
        return new NodeData(VALUE_1_3, LEVEL_2, DESCRIPTION_1_3,
                descriptions(DESCRIPTION_1_3, DEFAULT_LANGUAGE));
    }

    private NodeData childNode_1_1_1() {
        return new NodeData(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1,
                descriptions(DESCRIPTION_1_1_1, DEFAULT_LANGUAGE));
    }

    private NodeData childNode_1_1_2() {
        return new NodeData(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2,
                descriptions(DESCRIPTION_1_1_2, DEFAULT_LANGUAGE));
    }

    private NodeData childNode_1_2_1() {
        return new NodeData(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1,
                descriptions(DESCRIPTION_1_2_1, DEFAULT_LANGUAGE));
    }

    private NodeWithChildren treeNode_1(NodeData... children) {
        return new NodeWithChildren(VALUE_1, LEVEL_1, DESCRIPTION_1,
                descriptions(DESCRIPTION_1, DEFAULT_LANGUAGE), asList(children));
    }

    private NodeWithChildren treeNode_1_1(NodeData... children) {
        return new NodeWithChildren(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1,
                descriptions(DESCRIPTION_1_1, DEFAULT_LANGUAGE), asList(children));
    }

    private NodeWithChildren treeNode_1_2(NodeData... children) {
        return new NodeWithChildren(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2,
                descriptions(DESCRIPTION_1_2, DEFAULT_LANGUAGE), asList(children));
    }

    private NodeWithChildren treeNode_1_3(NodeData... children) {
        return new NodeWithChildren(VALUE_1_3, LEVEL_2, DESCRIPTION_1_3,
                descriptions(DESCRIPTION_1_3, DEFAULT_LANGUAGE), asList(children));
    }

    private NodeWithChildren treeNode_1_1_1() {
        return new NodeWithChildren(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1,
                descriptions(DESCRIPTION_1_1_1, DEFAULT_LANGUAGE), emptyList());
    }

    private NodeWithChildren treeNode_1_1_2() {
        return new NodeWithChildren(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2,
                descriptions(DESCRIPTION_1_1_2, DEFAULT_LANGUAGE), emptyList());
    }

    private NodeWithChildren treeNode_1_2_1() {
        return new NodeWithChildren(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1,
                descriptions(DESCRIPTION_1_2_1, DEFAULT_LANGUAGE), emptyList());
    }

    private void assertResult(Collection<NodeWithChildren> result, Collection<NodeWithChildren> expected) {

        //The implementation sorts both the tree nodes and the children therefore we expect the result in the given order.
        assertEquals(result, expected);
    }

    private int expectedSize(int depth, int breadth) {
        return IntStream.rangeClosed(0, depth).map(i -> Double.valueOf(Math.pow(breadth, i)).intValue()).sum();
    }

    private static List<LanguageDescription> descriptions(String description, String language) {
        return asList(new LanguageDescription(description, language));
    }
}