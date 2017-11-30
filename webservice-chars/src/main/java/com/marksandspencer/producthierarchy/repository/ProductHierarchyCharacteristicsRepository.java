package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductHierarchyCharacteristicsRepository extends MongoRepository<NodeCharacteristics, String> {
    @Query(value = "{_id : ?0}")
    NodeCharacteristics findByNodeID(String nodeID);
}