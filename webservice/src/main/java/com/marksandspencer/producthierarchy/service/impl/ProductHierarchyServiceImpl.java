package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProductHierarchyServiceImpl implements ProductHierarchyService {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ProductHierarchyRepository productHierarchyRepository;

    private static final String CHILD_NODE_LEVEL_08 = "08" ;

    @Autowired
    public ProductHierarchyServiceImpl(ProductHierarchyRepository productHierarchyRepository) {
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

        List<NodeWithParent> nodesWithParents =  nodes.stream().map(x -> new NodeWithParent(x, getParent(x, parentLevel))).collect(Collectors.toList());

        validateRequestAndResponseNodeValues(nodeValues, nodesWithParents, nodeLevel, parentLevel);

        return nodesWithParents;
    }

	@Override
    public NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
        Page<ProductHierarchyNode> childNodesPage = findChildNodes(nodeValue, nodeLevel, childrenLevel, pageable);

        Page<NodeData> childrenDataPage = childNodesPage.map(NodeData::new);

        NodeData node = findParent(nodeValue, nodeLevel, childrenLevel, childNodesPage);

        return new NodeWithChildren(node, childrenDataPage);
    }

    @Override
    public Page<ProductHierarchyNode> getProductHierarchyListing(final Pageable pageable) {

        Page<ProductHierarchyNode> productHierarchyListing = productHierarchyRepository.findByLevel(CHILD_NODE_LEVEL_08, pageable);

        return productHierarchyListing;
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

    protected NodeData getParent(ProductHierarchyNode node, String parentLevel) {
        return node.getParents().stream().filter(p -> parentLevel.equals(p.getLevel())).findFirst().get();
    }

    protected NoNodeFoundException noNodeFoundWithParentException(String nodeValue, String nodeLevel, String parentNodeLevel) {
        return new NoNodeFoundException("No level '" + parentNodeLevel + "' parent could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
    }

    protected NoNodeFoundException noNodeFoundWithChildrenException(String nodeValue, String nodeLevel, String childrenLevel) {
        return new NoNodeFoundException("No level '" + childrenLevel + "' children could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
    }

    protected void validateRequestAndResponseNodeValues(List<String> nodeValues, List<NodeWithParent> nodesWithParents, String nodeLevel, String parentNodeLevel) {
        Set<String> uniqueRequestNodeValues = new HashSet<>(nodeValues);
        Set<String> responseNodeValues = nodesWithParents.stream().map(x -> x.getValue()).collect(Collectors.toSet());

        if (uniqueRequestNodeValues.size() != responseNodeValues.size()) {
            uniqueRequestNodeValues.removeAll(responseNodeValues);
            logger.warn("No level '" + parentNodeLevel + "' parent could be found for the given node values:" + Arrays.toString(uniqueRequestNodeValues.toArray()) + " and node level: '" + nodeLevel + "'");
        }
    }

}
