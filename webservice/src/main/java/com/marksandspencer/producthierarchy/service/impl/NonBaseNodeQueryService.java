package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.utils.Pager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
public class NonBaseNodeQueryService extends AbstractNodeQueryService {

    private final ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    public NonBaseNodeQueryService(ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    @Override
    public NodeWithParent getNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel) {
        ProductHierarchyNode node = findNonBaseNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);

        NodeData childNode = getParent(node, nodeLevel);

        NodeData parent = getParent(node, parentLevel);

        NodeWithParent nodeWithParent = new NodeWithParent(childNode, parent);

        return nodeWithParent;
    }

    @Override
    public NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
        List<ProductHierarchyNode> childNodes = findNonBaseNodeChildren(nodeValue, nodeLevel, childrenLevel);

        List<NodeData> childrenData = childNodes.stream().map(phn -> getParent(phn, childrenLevel)).distinct().collect(toList());

        Page<NodeData> childrenDataPage = Pager.createPage(childrenData, pageable);

        NodeData node = getParent(childNodes.get(0), nodeLevel);

        NodeWithChildren nodeWithChildren = new NodeWithChildren(node, childrenDataPage);

        return nodeWithChildren;
    }

    private ProductHierarchyNode findNonBaseNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentNodeLevel) {
        Pageable firstPage = new PageRequest(0, 1);
        Page<ProductHierarchyNode> nodesWithParent = productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(nodeValue, nodeLevel, parentNodeLevel, firstPage);
        if (nodesWithParent.getContent().isEmpty()) {
            throw noNodeFoundWithParentException(nodeValue, nodeLevel, parentNodeLevel);
        }
        return nodesWithParent.getContent().get(0);
    }

    private List<ProductHierarchyNode> findNonBaseNodeChildren(String nodeValue, String nodeLevel, String childrenLevel) {
        List<ProductHierarchyNode> childNodes = productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(nodeValue, nodeLevel, childrenLevel);
        if (childNodes.isEmpty()) {
            throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
        }
        return childNodes;
    }

}
