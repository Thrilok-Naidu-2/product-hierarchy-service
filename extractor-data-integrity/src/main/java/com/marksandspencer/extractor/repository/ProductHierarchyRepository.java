package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * This class is the list of mongo queries that return ProductHierarchy objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchy, String> {

    long countByLevel(String level);

    ProductHierarchy findTopByOrderByLastUpdated();
}
