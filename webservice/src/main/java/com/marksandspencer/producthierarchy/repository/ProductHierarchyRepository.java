package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchyNode, String> {

    ProductHierarchyNode findByValueAndLevelAndParentsLevel(String value, String level, String parentLevel);

    Page<ProductHierarchyNode> findByLevelAndParentsValueAndParentsLevel(String nodeLevel, String parentNodeValue, String parentNodeLevel, Pageable pageable);
}
