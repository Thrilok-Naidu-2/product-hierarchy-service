package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchy, String> {

    int countByLevel(String level);

    int countByLeafNodeTrue();

    ProductHierarchy findTopByOrderByLastUpdated();
}