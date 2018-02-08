package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.NodeWithChildren;
import org.junit.Test;

import java.util.List;
import java.util.stream.IntStream;

import static com.marksandspencer.dataextract.testutils.ProductHierarchyTopDownTreeFactory.LEVELS;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTopDownTreeFactory.NODE_DESC_BASE;
import static com.marksandspencer.dataextract.testutils.ProductHierarchyTopDownTreeFactory.NODE_ID_BASE;
import static org.junit.Assert.assertEquals;

public class ProductHierarchyTopDownTreeFactoryTest {

	@Test
	public void buildFullTree() {
		List<NodeWithChildren> nodes = ProductHierarchyTopDownTreeFactory.buildFullTree(3);

		int expectedSize = expectedSize(LEVELS.length - 1, 3);

		assertEquals(expectedSize, nodes.size());
	}

	@Test
	public void buildTree() {
		List<NodeWithChildren> nodes = ProductHierarchyTopDownTreeFactory.buildTree(1, 2, 2);

		int expectedSize = expectedSize(2, 2);

		assertEquals(expectedSize, nodes.size());

		assertvalueWithPostfix(nodes, 0, "_1");
		assertvalueWithPostfix(nodes, 1, "_1_1");
		assertvalueWithPostfix(nodes, 2, "_1_2");
		assertvalueWithPostfix(nodes, 3, "_1_1_1");
		assertvalueWithPostfix(nodes, 4, "_1_1_2");
		assertvalueWithPostfix(nodes, 5, "_1_2_1");
		assertvalueWithPostfix(nodes, 6, "_1_2_2");

		assertDescriptionWithPostfix(nodes, 0, "_1");
		assertDescriptionWithPostfix(nodes, 1, "_1_1");
		assertDescriptionWithPostfix(nodes, 2, "_1_2");
		assertDescriptionWithPostfix(nodes, 3, "_1_1_1");
		assertDescriptionWithPostfix(nodes, 4, "_1_1_2");
		assertDescriptionWithPostfix(nodes, 5, "_1_2_1");
		assertDescriptionWithPostfix(nodes, 6, "_1_2_2");

		assertNumOfChildren(nodes, 0, 2);
		assertNumOfChildren(nodes, 1, 2);
		assertNumOfChildren(nodes, 2, 2);
		assertNumOfChildren(nodes, 3, 0);
		assertNumOfChildren(nodes, 4, 0);
		assertNumOfChildren(nodes, 5, 0);
		assertNumOfChildren(nodes, 6, 0);

		System.out.println(nodes);
	}

	private void assertvalueWithPostfix(List<NodeWithChildren> nodes, int index, String postFix) {
		assertEquals(NODE_ID_BASE + postFix, nodes.get(index).getValue());
	}

	private void assertDescriptionWithPostfix(List<NodeWithChildren> nodes, int index, String postFix) {
		assertEquals( NODE_DESC_BASE + postFix, nodes.get(index).getDescription());
	}

	private void assertNumOfChildren(List<NodeWithChildren> nodes, int index, int num) {
		assertEquals( num, nodes.get(index).getChildren().size());
	}

	private int expectedSize(int depth, int breadth) {
		return IntStream.rangeClosed(0, depth).map(i -> Double.valueOf(Math.pow(breadth, i)).intValue()).sum();
	}

}