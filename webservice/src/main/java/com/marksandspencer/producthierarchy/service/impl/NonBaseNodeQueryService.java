package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.cache.ProductHierarchyCache;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.utils.Pager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
public class NonBaseNodeQueryService extends AbstractNodeQueryService {

    private final ProductHierarchyRepository productHierarchyRepository;

    private final ProductHierarchyCache productHierarchyCache;

    @Autowired
    public NonBaseNodeQueryService(ProductHierarchyRepository productHierarchyRepository, ProductHierarchyCache productHierarchyCache) {
        this.productHierarchyRepository = productHierarchyRepository;
        this.productHierarchyCache = productHierarchyCache;
    }

    @Override
    public NodeWithParent getNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel) {
        ProductHierarchyNode node = findNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);

        NodeData childNode = getParent(node, nodeLevel);

        NodeData parent = getParent(node, parentLevel);

        return new NodeWithParent(childNode, parent);
    }

    @Override
    public List<NodeWithParent> getNodesWithParentAtLevel(List<String> nodeValues, String nodeLevel, String parentLevel) {
        List<ProductHierarchyNode> nodes = findNodesWithParentAtLevel(nodeValues, nodeLevel, parentLevel);
        List<NodeWithParent> nodeWithParents = new ArrayList<>();

        for (ProductHierarchyNode  node : nodes) {
            NodeData childNode = getParent(node, nodeLevel);
            NodeData parent = getParent(node, parentLevel);
            NodeWithParent nodeWithParent = new NodeWithParent(childNode, parent);
            if (!nodeWithParents.contains(nodeWithParent)) {
                nodeWithParents.add(nodeWithParent);
            }
        }
        return nodeWithParents;
    }

    @Override
    public NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
        List<ProductHierarchyNode> childNodes = findChildNodesCached(nodeValue, nodeLevel, childrenLevel);

        List<NodeData> childrenData = childNodes.stream().map(phn -> getParent(phn, childrenLevel)).distinct().collect(toList());

        Page<NodeData> childrenDataPage = Pager.createPage(childrenData, pageable);

        NodeData parent = getParent(childNodes.get(0), nodeLevel);

        return new NodeWithChildren(parent, childrenDataPage);
    }

    private ProductHierarchyNode findNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentNodeLevel) {
        Pageable firstPage = new PageRequest(0, 1);
        Page<ProductHierarchyNode> nodesWithParent = productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(nodeValue, nodeLevel, parentNodeLevel, firstPage);
        if (nodesWithParent.getContent().isEmpty()) {
            throw noNodeFoundWithParentException(nodeValue, nodeLevel, parentNodeLevel);
        }
        return nodesWithParent.getContent().get(0);
    }

    private List<ProductHierarchyNode> findNodesWithParentAtLevel(List<String> nodeValues, String nodeLevel, String parentNodeLevel) {

        List<ProductHierarchyNode> productHierarchyNodes = productHierarchyRepository.findNodesHaveGivenParentsAndOtherParentAtLevel(nodeValues, nodeLevel, parentNodeLevel);
        if (productHierarchyNodes == null || productHierarchyNodes.isEmpty()) {
            throw noNodesFoundWithParentException(nodeLevel, parentNodeLevel);
        }
        return productHierarchyNodes;
    }

    //TODO: this is replaced by #findChildNodesCached temporarily as a workaround for performance problem
    private List<ProductHierarchyNode> findChildNodes(String nodeValue, String nodeLevel, String childrenLevel) {
        List<ProductHierarchyNode> childNodes = productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(nodeValue, nodeLevel, childrenLevel);
        if (childNodes.isEmpty()) {
            throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
        }
        return childNodes;
    }

    private List<ProductHierarchyNode> findChildNodesCached(String nodeValue, String nodeLevel, String childrenLevel) {
        List<ProductHierarchyNode> allNodes = productHierarchyCache.getAllNodes();
        List<ProductHierarchyNode> filteredNodes = allNodes.stream().filter(phn -> getParent(phn, nodeLevel).getValue().equals(nodeValue)).collect(toList());
        if (filteredNodes.isEmpty()) {
            throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
        }
        return filteredNodes;
    }

}
