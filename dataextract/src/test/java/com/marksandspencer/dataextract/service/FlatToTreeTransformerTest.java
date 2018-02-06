package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.ProductHierarchyTreeNode;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FlatToTreeTransformerTest {

	private PostQueryEntityProcessor processor;

	private static final String LEVEL_1 = "01";

	private static final String LEVEL_2 = "02";

	private static final String LEVEL_3 = "03";

	private static final String VALUE_1 = "MS1";

	private static final String VALUE_2 = "MS2";

	private static final String VALUE_3 = "MS3";

	private static final String SECONDARY_VALUE_1 = "MS1-02";

	private static final String SECONDARY_VALUE_2 = "MS2-02";

	private static final String SECONDARY_VALUE_3 = "MS3-02";

	private static final String DESCRIPTION_1 = "The top of the tree";

	private static final String DESCRIPTION_2 = "Level 2 child node";

	private static final String DESCRIPTION_3 = "Level 3 child node";
	
	private static final String SECONDARY_DESCRIPTION = " - 2";

	private ProductHierarchyNode grandfatherNode = new ProductHierarchyNode(VALUE_1, LEVEL_1, DESCRIPTION_1, null);

	private ProductHierarchyNode parentNode = new ProductHierarchyNode(VALUE_2, LEVEL_2, DESCRIPTION_2, null);

	private ProductHierarchyNode childNode = new ProductHierarchyNode(VALUE_3, LEVEL_3, DESCRIPTION_3, null);

	private ProductHierarchyNode secondGrandfatherNode = new ProductHierarchyNode(SECONDARY_VALUE_1, LEVEL_1, DESCRIPTION_1 + SECONDARY_DESCRIPTION, null);

	private ProductHierarchyNode secondParentNode = new ProductHierarchyNode(SECONDARY_VALUE_2, LEVEL_2, DESCRIPTION_2 + SECONDARY_DESCRIPTION, null);

	private ProductHierarchyNode secondChildNode = new ProductHierarchyNode(SECONDARY_VALUE_3, LEVEL_3, DESCRIPTION_3 + SECONDARY_DESCRIPTION, null);

	private ProductHierarchyNode sameParentChildNode = new ProductHierarchyNode(SECONDARY_VALUE_3, LEVEL_3, DESCRIPTION_3 + " - same parent", null);

	private ProductHierarchyNode sameGrandfatherChildNode = new ProductHierarchyNode(SECONDARY_VALUE_3, LEVEL_3, DESCRIPTION_3 + " - same grandfather", null);

	private ProductHierarchyTreeNode firstExpectedNode;

	private ProductHierarchyTreeNode secondExpectedNode;

	private ProductHierarchyTreeNode thirdExpectedNode;


	@Before
	public void setUp() {
		processor = new FlatToTreeTransformer();
		parentNode.setParents(Arrays.asList(new NodeData(grandfatherNode.getValue(), grandfatherNode.getLevel(), grandfatherNode.getDescription())));
		childNode.setParents(Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription()), new NodeData(grandfatherNode.getValue(), grandfatherNode.getLevel(), grandfatherNode.getDescription())));


		secondParentNode.setParents(Arrays.asList(new NodeData(secondGrandfatherNode.getValue(), secondGrandfatherNode.getLevel(), secondGrandfatherNode.getDescription())));
		secondChildNode.setParents(Arrays.asList(new NodeData(secondParentNode.getValue(), secondParentNode.getLevel(), secondParentNode.getDescription()), new NodeData(secondGrandfatherNode.getValue(), secondGrandfatherNode.getLevel(), secondGrandfatherNode.getDescription())));

		sameParentChildNode.setParents(Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription()), new NodeData(grandfatherNode.getValue(), grandfatherNode.getLevel(), grandfatherNode.getDescription())));
		sameGrandfatherChildNode.setParents(Arrays.asList(new NodeData(secondParentNode.getValue(), secondParentNode.getLevel(), secondParentNode.getDescription()), new NodeData(grandfatherNode.getValue(), grandfatherNode.getLevel(), grandfatherNode.getDescription())));
	}

	@Test
	public void shouldCorrectlyInvertNode() {
		firstExpectedNode = new ProductHierarchyTreeNode(VALUE_1, LEVEL_1, DESCRIPTION_1, Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription())));
		secondExpectedNode = new ProductHierarchyTreeNode(VALUE_2, LEVEL_2, DESCRIPTION_2, Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription())));
		thirdExpectedNode = new ProductHierarchyTreeNode(VALUE_3, LEVEL_3, DESCRIPTION_3, new ArrayList<NodeData>());
		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode));
	}

	@Test
	public void shouldCorrectlyProcessMultipleNodes() {
		ProductHierarchyTreeNode firstExpectedNode = new ProductHierarchyTreeNode(VALUE_1, LEVEL_1, DESCRIPTION_1, Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription())));
		ProductHierarchyTreeNode secondExpectedNode = new ProductHierarchyTreeNode(SECONDARY_VALUE_1, LEVEL_1, DESCRIPTION_1 + SECONDARY_DESCRIPTION, Arrays.asList(new NodeData(secondParentNode.getValue(), secondParentNode.getLevel(), secondParentNode.getDescription())));
		ProductHierarchyTreeNode thirdExpectedNode = new ProductHierarchyTreeNode(VALUE_2, LEVEL_2, DESCRIPTION_2, Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription())));
		ProductHierarchyTreeNode fourthExpectedNode = new ProductHierarchyTreeNode(SECONDARY_VALUE_2, LEVEL_2, DESCRIPTION_2 + SECONDARY_DESCRIPTION, Arrays.asList(new NodeData(secondChildNode.getValue(), secondChildNode.getLevel(), secondChildNode.getDescription())));
		ProductHierarchyTreeNode fifthExpectedNode = new ProductHierarchyTreeNode(VALUE_3, LEVEL_3, DESCRIPTION_3, new ArrayList<NodeData>());
		ProductHierarchyTreeNode sixthExpectedNode = new ProductHierarchyTreeNode(SECONDARY_VALUE_3, LEVEL_3, DESCRIPTION_3 + SECONDARY_DESCRIPTION, new ArrayList<NodeData>());

		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode, secondChildNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode, fourthExpectedNode, fifthExpectedNode, sixthExpectedNode));

	}

	@Test
	public void shouldCorrectlyCombineDifferentNodesWithSameParent() {
		ProductHierarchyTreeNode firstExpectedNode = new ProductHierarchyTreeNode(VALUE_1, LEVEL_1, DESCRIPTION_1, Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription())));
		ProductHierarchyTreeNode secondExpectedNode = new ProductHierarchyTreeNode(VALUE_2, LEVEL_2, DESCRIPTION_2, Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription()),
				new NodeData(sameParentChildNode.getValue(), sameParentChildNode.getLevel(), sameParentChildNode.getDescription())));
		ProductHierarchyTreeNode thirdExpectedNode = new ProductHierarchyTreeNode(VALUE_3, LEVEL_3, DESCRIPTION_3, new ArrayList<NodeData>());
		ProductHierarchyTreeNode fourthExpectedNode = new ProductHierarchyTreeNode(SECONDARY_VALUE_3, LEVEL_3, DESCRIPTION_3 + " - same parent", new ArrayList<NodeData>());
		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode, sameParentChildNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode, fourthExpectedNode));

	}

	@Test
	public void shouldCorrectlyCombineDifferentNodesWithSameGrandfather() {
		ProductHierarchyTreeNode firstExpectedNode = new ProductHierarchyTreeNode(VALUE_1, LEVEL_1, DESCRIPTION_1, Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription()),
				new NodeData(secondParentNode.getValue(), secondParentNode.getLevel(), secondParentNode.getDescription())));
		ProductHierarchyTreeNode secondExpectedNode = new ProductHierarchyTreeNode(VALUE_2, LEVEL_2, DESCRIPTION_2, Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription())));
		ProductHierarchyTreeNode thirdExpectedNode = new ProductHierarchyTreeNode(SECONDARY_VALUE_2, LEVEL_2, DESCRIPTION_2 + SECONDARY_DESCRIPTION, Arrays.asList(new NodeData(sameGrandfatherChildNode.getValue(), sameGrandfatherChildNode.getLevel(), sameGrandfatherChildNode.getDescription())));
		ProductHierarchyTreeNode fourthExpectedNode = new ProductHierarchyTreeNode(VALUE_3, LEVEL_3, DESCRIPTION_3, new ArrayList<NodeData>());
		ProductHierarchyTreeNode fifthExpectedNode = new ProductHierarchyTreeNode(SECONDARY_VALUE_3, LEVEL_3, DESCRIPTION_3 + " - same grandfather", new ArrayList<NodeData>());
		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode, sameGrandfatherChildNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode, fourthExpectedNode, fifthExpectedNode));

	}


}