package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NodeCharacteristicsRepository extends MongoRepository<NodeCharacteristics, String> {

}
