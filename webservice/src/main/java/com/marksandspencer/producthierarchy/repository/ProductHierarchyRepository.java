package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchyNode, String> {

    ProductHierarchyNode findByNodeValueAndParentNodeLevel(String nodeValue, String parentNodeLevel);

    List<ProductHierarchyNode> findByNodeLevelAndParentNodeValue(String nodeLevel, String parentNodeValue);
}
