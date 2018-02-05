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

	private ProductHierarchyNode grandfatherNode;

	private ProductHierarchyNode parentNode;

	private ProductHierarchyNode childNode;

	@Before
	public void setUp() {
		processor = new FlatToTreeTransformer();
		grandfatherNode = new ProductHierarchyNode("MS1", "01", "The top of the tree", null);
		parentNode = new ProductHierarchyNode("MS2", "02", "Level 2 child node", Arrays.asList(new NodeData(grandfatherNode.getValue(), grandfatherNode.getLevel(), grandfatherNode.getDescription())));
		childNode = new ProductHierarchyNode("MS3", "03", "Level 3 child node", Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription()), new NodeData(grandfatherNode.getValue(), grandfatherNode.getLevel(), grandfatherNode.getDescription())));
	}

	@Test
	public void shouldCorrectlyInvertNode() {
		ProductHierarchyTreeNode firstExpectedNode = new ProductHierarchyTreeNode("MS1", "01", "The top of the tree", Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription())));
		ProductHierarchyTreeNode secondExpectedNode = new ProductHierarchyTreeNode("MS2", "02", "Level 2 child node", Arrays.asList(new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription())));
		ProductHierarchyTreeNode thirdExpectedNode = new ProductHierarchyTreeNode("MS3", "03", "Level 3 child node", new ArrayList<NodeData>());
		List<ProductHierarchyTreeNode> topDownNodes = processor.process(Arrays.asList(childNode));
		Assert.assertEquals(topDownNodes, Arrays.asList(firstExpectedNode, secondExpectedNode, thirdExpectedNode));
	}


}