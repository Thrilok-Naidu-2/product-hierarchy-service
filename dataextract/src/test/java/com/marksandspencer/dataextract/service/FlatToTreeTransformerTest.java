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

	private final String level1 = "01";

	private final String level2 = "02";

	private final String level3 = "03";

	private final String value1 = "MS1";

	private final String value2 = "MS2";

	private final String value3 = "MS3";

	private final String secondaryValue1 = "MS1-02";

	private final String secondaryValue2 = "MS2-02";

	private final String secondaryValue3 = "MS3-02";

	private final String description1 = "The top of the tree";

	private final String description2 = "Level 2 child node";

	private final String description3 = "Level 3 child node";
	
	private final String secondaryDescription = " - 2";

	private ProductHierarchyNode grandfatherNode = new ProductHierarchyNode(value1, level1, description1, null);

	private ProductHierarchyNode parentNode = new ProductHierarchyNode(value2, level2, description2, null);

	private ProductHierarchyNode childNode = new ProductHierarchyNode(value3, level3, description3, null);

	private ProductHierarchyNode secondGrandfatherNode = new ProductHierarchyNode(secondaryValue1, level1, description1 + secondaryDescription, null);

	private ProductHierarchyNode secondParentNode = new ProductHierarchyNode(secondaryValue2, level2, description2 + secondaryDescription, null);

	private ProductHierarchyNode secondChildNode = new ProductHierarchyNode(secondaryValue3, level3, description3 + secondaryDescription, null);

	private ProductHierarchyNode sameParentChildNode = new ProductHierarchyNode(secondaryValue3, level3, description3 + " - same parent", null);

	private ProductHierarchyNode sameGrandfatherChildNode = new ProductHierarchyNode(secondaryValue3, level3, description3 + " - same grandfather", null);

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
		firstExpectedNode = new ProductHierarchyTreeNode(value1, level1, description1, Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription())));
		secondExpectedNode = new ProductHierarchyTreeNode(value2, level2, description2, Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription())));
		thirdExpectedNode = new ProductHierarchyTreeNode(value3, level3, description3, new ArrayList<NodeData>());
		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode));
	}

	@Test
	public void shouldCorrectlyProcessMultipleNodes() {
		ProductHierarchyTreeNode firstExpectedNode = new ProductHierarchyTreeNode(value1, level1, description1, Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription())));
		ProductHierarchyTreeNode secondExpectedNode = new ProductHierarchyTreeNode(secondaryValue1, level1, description1 + secondaryDescription, Arrays.asList(new NodeData(secondParentNode.getValue(), secondParentNode.getLevel(), secondParentNode.getDescription())));
		ProductHierarchyTreeNode thirdExpectedNode = new ProductHierarchyTreeNode(value2, level2, description2, Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription())));
		ProductHierarchyTreeNode fourthExpectedNode = new ProductHierarchyTreeNode(secondaryValue2, level2, description2 + secondaryDescription, Arrays.asList(new NodeData(secondChildNode.getValue(), secondChildNode.getLevel(), secondChildNode.getDescription())));
		ProductHierarchyTreeNode fifthExpectedNode = new ProductHierarchyTreeNode(value3, level3, description3, new ArrayList<NodeData>());
		ProductHierarchyTreeNode sixthExpectedNode = new ProductHierarchyTreeNode(secondaryValue3, level3, description3 + secondaryDescription, new ArrayList<NodeData>());

		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode, secondChildNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode, fourthExpectedNode, fifthExpectedNode, sixthExpectedNode));

	}

	@Test
	public void shouldCorrectlyCombineDifferentNodesWithSameParent() {
		ProductHierarchyTreeNode firstExpectedNode = new ProductHierarchyTreeNode(value1, level1, description1, Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription())));
		ProductHierarchyTreeNode secondExpectedNode = new ProductHierarchyTreeNode(value2, level2, description2, Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription()),
				new NodeData(sameParentChildNode.getValue(), sameParentChildNode.getLevel(), sameParentChildNode.getDescription())));
		ProductHierarchyTreeNode thirdExpectedNode = new ProductHierarchyTreeNode(value3, level3, description3, new ArrayList<NodeData>());
		ProductHierarchyTreeNode fourthExpectedNode = new ProductHierarchyTreeNode(secondaryValue3, level3, description3 + " - same parent", new ArrayList<NodeData>());
		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode, sameParentChildNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode, fourthExpectedNode));

	}

	@Test
	public void shouldCorrectlyCombineDifferentNodesWithSameGrandfather() {
		ProductHierarchyTreeNode firstExpectedNode = new ProductHierarchyTreeNode(value1, level1, description1, Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription()),
				new NodeData(secondParentNode.getValue(), secondParentNode.getLevel(), secondParentNode.getDescription())));
		ProductHierarchyTreeNode secondExpectedNode = new ProductHierarchyTreeNode(value2, level2, description2, Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription())));
		ProductHierarchyTreeNode thirdExpectedNode = new ProductHierarchyTreeNode(secondaryValue2, level2, description2 + secondaryDescription, Arrays.asList(new NodeData(sameGrandfatherChildNode.getValue(), sameGrandfatherChildNode.getLevel(), sameGrandfatherChildNode.getDescription())));
		ProductHierarchyTreeNode fourthExpectedNode = new ProductHierarchyTreeNode(value3, level3, description3, new ArrayList<NodeData>());
		ProductHierarchyTreeNode fifthExpectedNode = new ProductHierarchyTreeNode(secondaryValue3, level3, description3 + " - same grandfather", new ArrayList<NodeData>());
		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode, sameGrandfatherChildNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode, fourthExpectedNode, fifthExpectedNode));

	}


}