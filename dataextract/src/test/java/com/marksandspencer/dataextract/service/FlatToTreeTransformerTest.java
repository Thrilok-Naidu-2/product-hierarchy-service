package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.ProductHierarchyTreeNode;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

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
		grandfatherNode = new ProductHierarchyNode("MS", "01", "The top of the tree", null);
		parentNode = new ProductHierarchyNode("MS", "02", "Level 2 child node", Arrays.asList(new NodeData(grandfatherNode.getValue(), grandfatherNode.getLevel(), grandfatherNode.getDescription())));
		childNode = new ProductHierarchyNode("MS", "03", "Level 3 child node", Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription()), new NodeData(grandfatherNode.getValue(), grandfatherNode.getLevel(), grandfatherNode.getDescription())));
	}

	@Test
	public void shouldCorrectlyInvertNode() {
		ProductHierarchyTreeNode expectedNode = new ProductHierarchyTreeNode("MS", "01", "The top of the tree", Arrays.asList(new NodeData(parentNode.getValue(), parentNode.getLevel(), parentNode.getDescription()),
				new NodeData(childNode.getValue(), childNode.getLevel(), childNode.getDescription())));
		List<ProductHierarchyTreeNode> topDownNode = processor.process(Arrays.asList(childNode));
		Assert.assertEquals(topDownNode, Arrays.asList(expectedNode));
	}


}