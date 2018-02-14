package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.NodeWithChildReferences;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public class TreeBuilder implements PostQueryEntityProcessor<ProductHierarchyNode, NodeWithChildReferences> {

	private final FlatToTreeTransformer flatToTreeTransformer;

	private final TreeStitcher treeStitcher;

	@Autowired
	public TreeBuilder(final FlatToTreeTransformer flatToTreeTransformer, final TreeStitcher treeStitcher) {
		this.flatToTreeTransformer = flatToTreeTransformer;
		this.treeStitcher = treeStitcher;
	}

	@Override
	public NodeWithChildReferences process(final List<ProductHierarchyNode> entities) {



		return null;
	}
}
