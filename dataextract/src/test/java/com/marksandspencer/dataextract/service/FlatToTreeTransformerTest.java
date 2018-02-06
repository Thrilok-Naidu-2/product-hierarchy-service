package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.ProductHierarchyTreeNode;
import org.junit.Before;
import org.junit.Test;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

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

	private static final String VALUE_1_2_1 = "value_1_2_1";

	private static final String DESCRIPTION_1 = "description_1";

	private static final String DESCRIPTION_1_1 = "description_1_1";

	private static final String DESCRIPTION_1_1_1 = "description_1_1_1";

	private static final String DESCRIPTION_1_1_2 = "description_1_1_2";

	private static final String DESCRIPTION_1_2 = "description_1_2";

	private static final String DESCRIPTION_1_2_1 = "description_1_2_1";

	@Before
	public void setUp() {
		transformer = new FlatToTreeTransformer();
	}

	@Test
	public void shouldnotCreateTreeNodesForNoFlatNode() {
		List<ProductHierarchyNode> flatNodes = emptyList();

		List<ProductHierarchyTreeNode> topDownNodes = transformer.process(flatNodes);

		assertTrue(topDownNodes.isEmpty());
	}

	@Test
	public void shouldCreateTreeNodesForSingleFlatNode() {
		List<ProductHierarchyNode> flatNodes = asList(
				flatNode_1_1_1(
						parentNode_1_1(),
						parentNode_1()
				)
		);

		List<ProductHierarchyTreeNode> topDownNodes = transformer.process(flatNodes);

		List<ProductHierarchyTreeNode> expectedTreeNodes = asList(
				treeNode_1(
						childNode_1_1()
				),
				treeNode_1_1(
						childNode_1_1_1()
				),
				treeNode_1_1_1()
		);

		assertResult(topDownNodes, expectedTreeNodes);
	}

	@Test
	public void shouldCreateTreeNodesForSingleFlatNode_orderDoesNotMatter() {
		List<ProductHierarchyNode> flatNodes = asList(
				flatNode_1_1_1(
						parentNode_1_1(),
						parentNode_1()
				)
		);

		List<ProductHierarchyTreeNode> topDownNodes = transformer.process(flatNodes);

		List<ProductHierarchyTreeNode> expectedTreeNodes = asList(
				treeNode_1_1_1(),
				treeNode_1(
						childNode_1_1()
				),
				treeNode_1_1(
						childNode_1_1_1()
				)
		);

		assertResult(topDownNodes, expectedTreeNodes);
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

		List<ProductHierarchyTreeNode> topDownNodes = transformer.process(flatNodes);

		List<ProductHierarchyTreeNode> expectedTreeNodes = asList(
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

		assertResult(topDownNodes, expectedTreeNodes);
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

		List<ProductHierarchyTreeNode> topDownNodes = transformer.process(flatNodes);

		List<ProductHierarchyTreeNode> expectedTreeNodes = asList(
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

		assertResult(topDownNodes, expectedTreeNodes);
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
				)
		);

		List<ProductHierarchyTreeNode> topDownNodes = transformer.process(flatNodes);

		List<ProductHierarchyTreeNode> expectedTreeNodes = asList(
				treeNode_1(
						childNode_1_1(),
						childNode_1_2()
				),
				treeNode_1_1(
						childNode_1_1_1(),
						childNode_1_1_2()
				),
				treeNode_1_2(
						childNode_1_2_1()
				),
				treeNode_1_1_1(),
				treeNode_1_1_2(),
				treeNode_1_2_1()
		);

		assertResult(topDownNodes, expectedTreeNodes);
	}

	private NodeData parentNode_1() {
		return new NodeData(VALUE_1, LEVEL_1, DESCRIPTION_1);
	}

	private NodeData parentNode_1_1() {
		return new NodeData(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1);
	}

	private NodeData parentNode_1_2() {
		return new NodeData(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2);
	}

	private ProductHierarchyNode flatNode_1_1_1(NodeData... parents) {
		return new ProductHierarchyNode(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1, asList(parents));
	}

	private ProductHierarchyNode flatNode_1_1_2(NodeData... parents) {
		return new ProductHierarchyNode(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2, asList(parents));
	}

	private ProductHierarchyNode flatNode_1_2_1(NodeData... parents) {
		return new ProductHierarchyNode(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1, asList(parents));
	}

	private NodeData childNode_1_1() {
		return new NodeData(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1);
	}

	private NodeData childNode_1_2() {
		return new NodeData(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2);
	}

	private NodeData childNode_1_1_1() {
		return new NodeData(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1);
	}

	private NodeData childNode_1_1_2() {
		return new NodeData(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2);
	}

	private NodeData childNode_1_2_1() {
		return new NodeData(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1);
	}

	private ProductHierarchyTreeNode treeNode_1(NodeData... children) {
		return new ProductHierarchyTreeNode(VALUE_1, LEVEL_1, DESCRIPTION_1, asList(children));
	}

	private ProductHierarchyTreeNode treeNode_1_1(NodeData... children) {
		return new ProductHierarchyTreeNode(VALUE_1_1, LEVEL_2, DESCRIPTION_1_1, asList(children));
	}

	private ProductHierarchyTreeNode treeNode_1_2(NodeData... children) {
		return new ProductHierarchyTreeNode(VALUE_1_2, LEVEL_2, DESCRIPTION_1_2, asList(children));
	}

	private ProductHierarchyTreeNode treeNode_1_1_1() {
		return new ProductHierarchyTreeNode(VALUE_1_1_1, LEVEL_3, DESCRIPTION_1_1_1, emptyList());
	}

	private ProductHierarchyTreeNode treeNode_1_1_2() {
		return  new ProductHierarchyTreeNode(VALUE_1_1_2, LEVEL_3, DESCRIPTION_1_1_2, emptyList());
	}

	private ProductHierarchyTreeNode treeNode_1_2_1() {
		return new ProductHierarchyTreeNode(VALUE_1_2_1, LEVEL_3, DESCRIPTION_1_2_1, emptyList());
	}

	private void assertResult(Collection<ProductHierarchyTreeNode> result, Collection<ProductHierarchyTreeNode> expected) {

		assertEquals(expected.size(), result.size());

		Set<ProductHierarchyTreeNode> unorderedResults = new HashSet<>(result);

		Set<ProductHierarchyTreeNode> unorderedExpectation = new HashSet<>(expected);

		assertEquals(unorderedExpectation, unorderedResults);
	}

}