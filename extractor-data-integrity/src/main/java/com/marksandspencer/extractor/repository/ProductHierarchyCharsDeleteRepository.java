package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductHierDelete;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ProductHierarchyCharsDeleteRepository extends MongoRepository<ProductHierDelete, String> {

    List<ProductHierDelete> findNodeIdByLastUpdatedBetween(Instant startTime, Instant endTime);
}
