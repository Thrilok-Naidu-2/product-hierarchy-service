package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.characteristics.NodeCharacteristics;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NodeCharacteristicsRepository extends MongoRepository<NodeCharacteristics, String> {
}
