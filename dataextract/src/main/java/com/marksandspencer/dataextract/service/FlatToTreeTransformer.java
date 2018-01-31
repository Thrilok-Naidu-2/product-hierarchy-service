package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.ProductHierarchyTreeNode;

import java.util.List;

public class FlatToTreeTransformer implements PostQueryEntityProcessor<ProductHierarchyNode, ProductHierarchyTreeNode> {

	@Override
	public List<ProductHierarchyTreeNode> process(final List<ProductHierarchyNode> entities) {
		return null;
	}
}
