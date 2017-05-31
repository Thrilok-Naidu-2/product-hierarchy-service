package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchyNode, String> {

    ProductHierarchyNode findByValueAndLevelAndParentsLevel(String value, String level, String parentLevel);

    List<ProductHierarchyNode> findByLevelAndParentsValueAndParentsLevel(String nodeLevel, String parentNodeValue, String parentNodeLevel);
}
