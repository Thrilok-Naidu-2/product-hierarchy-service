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

import java.util.ArrayList;
import java.util.List;

@Service
public class BaseNodeQueryService extends AbstractNodeQueryService {

    private final ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    public BaseNodeQueryService(ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    @Override
    public NodeWithParent getNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel) {
        ProductHierarchyNode node = findNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);

        NodeData parentNode = getParent(node, parentLevel);

        return new NodeWithParent(node, parentNode);
    }

    @Override
    public List<NodeWithParent> getNodesWithParentAtLevel(List<String> nodeValues, String nodeLevel, String parentLevel) {
        List<ProductHierarchyNode> nodes = findNodesWithParentAtLevel(nodeValues, nodeLevel, parentLevel);
        List<NodeWithParent> nodeWithParents = new ArrayList<>();

        for (ProductHierarchyNode  productHierarchyNode :nodes) {
            NodeData parentNode = getParent(productHierarchyNode, parentLevel);
            nodeWithParents.add(new NodeWithParent(productHierarchyNode, parentNode));

        }
        return nodeWithParents;
    }

    @Override
    public NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
        Page<ProductHierarchyNode> childNodesPage = findChildNodes(nodeValue, nodeLevel, childrenLevel, pageable);

        Page<NodeData> childrenDataPage = childNodesPage.map(NodeData::new);

        NodeData node = findParent(nodeValue, nodeLevel, childrenLevel, childNodesPage);

        return new NodeWithChildren(node, childrenDataPage);
    }

    private ProductHierarchyNode findNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentNodeLevel) {
        ProductHierarchyNode node = productHierarchyRepository.findByValueAndLevelAndParentsLevel(nodeValue, nodeLevel, parentNodeLevel);
        if (node == null) {
            throw noNodeFoundWithParentException(nodeValue, nodeLevel, parentNodeLevel);
        }
        return node;
    }

    private List<ProductHierarchyNode> findNodesWithParentAtLevel(List<String> nodeValues, String nodeLevel, String parentNodeLevel) {
        List<ProductHierarchyNode> nodes = productHierarchyRepository.findByValuesAndLevelAndParentsLevel(nodeValues, nodeLevel, parentNodeLevel);
        if (nodes == null || nodes.isEmpty()) {
            throw noNodesFoundWithParentException(nodeLevel, parentNodeLevel);
        }
        return nodes;
    }

    private Page<ProductHierarchyNode> findChildNodes(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
        Page<ProductHierarchyNode> childNodesPage = productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childrenLevel, nodeValue, nodeLevel, pageable);
        if (childNodesPage.getTotalElements() == 0) {
            throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
        }
        return childNodesPage;
    }

    private NodeData findParent(String nodeValue, String nodeLevel, String childrenLevel, Page<ProductHierarchyNode> childNodesPage) {
        if (childNodesPage.getContent().isEmpty()) {
            //If there are no records for a page, need to find the parent anyway. Trying to find it on the first page.
            Pageable firstPage = new PageRequest(0, 1);
            Page<ProductHierarchyNode> firstPageNodes = findChildNodes(nodeValue, nodeLevel, childrenLevel, firstPage);
            if (firstPageNodes.getContent().size() == 0) {
                throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
            }
            return getParent(firstPageNodes.getContent().get(0), nodeLevel);
        } else {
            return getParent(childNodesPage.getContent().get(0), nodeLevel);
        }
    }

}
