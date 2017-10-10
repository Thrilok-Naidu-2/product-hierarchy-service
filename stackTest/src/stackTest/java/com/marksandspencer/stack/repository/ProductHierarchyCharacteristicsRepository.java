package com.marksandspencer.stack.repository;

import com.marksandspencer.stack.domain.characteristics.NodeCharacteristicsPlaceholder;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductHierarchyCharacteristicsRepository extends MongoRepository<NodeCharacteristicsPlaceholder, String> {
}