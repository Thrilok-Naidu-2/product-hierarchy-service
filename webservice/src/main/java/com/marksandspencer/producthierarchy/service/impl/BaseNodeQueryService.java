package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class BaseNodeQueryService extends AbstractNodeQueryService {

    private final ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    public BaseNodeQueryService(ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    @Override
    public NodeWithParent getNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel) {
        ProductHierarchyNode childNode = findBaseNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);

        NodeData parentNode = getParent(childNode, parentLevel);

        NodeWithParent nodeWithParent = new NodeWithParent(childNode, parentNode);

        return nodeWithParent;
    }

    @Override
    public NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
        Page<ProductHierarchyNode> childNodesPage = findBaseNodeChildren(nodeValue, nodeLevel, childrenLevel, pageable);

        Page<NodeData> childrenDataPage = childNodesPage.map(NodeData::new);

        NodeData node = findParent(nodeValue, nodeLevel, childrenLevel, childNodesPage);

        NodeWithChildren nodeWithChildren = new NodeWithChildren(node, childrenDataPage);

        return nodeWithChildren;
    }

    private ProductHierarchyNode findBaseNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentNodeLevel) {
        ProductHierarchyNode node = productHierarchyRepository.findByValueAndLevelAndParentsLevel(nodeValue, nodeLevel, parentNodeLevel);
        if (node == null) {
            throw noNodeFoundWithParentException(nodeValue, nodeLevel, parentNodeLevel);
        }
        return node;
    }

    private NodeData findParent(String nodeValue, String nodeLevel, String childrenLevel, Page<ProductHierarchyNode> childNodesPage) {
        if (childNodesPage.getContent().isEmpty()) {
            Pageable firstPage = new PageRequest(0, 1);
            Page<ProductHierarchyNode> firstPageNodes = findBaseNodeChildren(nodeValue, nodeLevel, childrenLevel, firstPage);
            if (firstPageNodes.getContent().size() == 0) {
                throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
            }
            return getParent(firstPageNodes.getContent().get(0), nodeLevel);
        } else {
            return getParent(childNodesPage.getContent().get(0), nodeLevel);
        }
    }

    private Page<ProductHierarchyNode> findBaseNodeChildren(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
        Page<ProductHierarchyNode> childNodesPage = productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childrenLevel, nodeValue, nodeLevel, pageable);
        if (childNodesPage.getTotalElements() == 0) {
            throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
        }
        return childNodesPage;
    }

}
