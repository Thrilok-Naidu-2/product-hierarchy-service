package com.marksandspencer.dataextract.transformation;

import com.marksandspencer.dataextract.domain.NodeWithChildReferences;
import com.marksandspencer.dataextract.domain.NodeWithChildren;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.service.PostQueryEntityProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

import static com.marksandspencer.dataextract.domain.HierarchyLevel.ORGANISATION;
import static com.marksandspencer.dataextract.domain.HierarchyLevel.fromCode;

@Component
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

        List<NodeWithChildren> nodesWithChildren = flatToTreeTransformer.process(entities);

        Optional<NodeWithChildren> topNode = getTopNode(nodesWithChildren);

        return topNode.map(tn -> treeStitcher.stitchTree(tn, nodesWithChildren)).orElse(null);
    }

    private Optional<NodeWithChildren> getTopNode(List<NodeWithChildren> nodesWithChildren) {
        return nodesWithChildren.stream().filter(this::isTopNode).findFirst();
    }

    private boolean isTopNode(NodeWithChildren node) {
        return ORGANISATION == fromCode(node.getLevel());
    }

}
