package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchyNode, String> {
}
