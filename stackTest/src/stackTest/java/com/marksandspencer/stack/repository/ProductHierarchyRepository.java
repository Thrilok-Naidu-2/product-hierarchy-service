package com.marksandspencer.stack.repository;

import com.marksandspencer.stack.domain.ProductHierarchyPlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchyPlaceholder, String> {
}