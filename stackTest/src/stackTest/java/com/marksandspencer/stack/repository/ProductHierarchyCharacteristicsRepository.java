package com.marksandspencer.stack.repository;

import com.marksandspencer.stack.domain.ProductHierarchyCharacteristicsPlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductHierarchyCharacteristicsRepository extends MongoRepository<ProductHierarchyCharacteristicsPlaceholder, String> {
}