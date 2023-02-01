package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchyChars;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ProductHierarchyCharsRepository extends MongoRepository<ProductHierarchyChars, String> {

    List<ProductHierarchyChars> findNodeIdByLastUpdatedBetween(Instant startTime, Instant endTime);
}
