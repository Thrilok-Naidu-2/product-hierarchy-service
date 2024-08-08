package com.marksandspencer.extractor.repository;

import com.marksandspencer.extractor.domain.mq.StandAloneDataExtractStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StandAloneDataExtractStatusRepository extends MongoRepository<StandAloneDataExtractStatus, String> {
    long deleteByExtractName(String extractName);

}
