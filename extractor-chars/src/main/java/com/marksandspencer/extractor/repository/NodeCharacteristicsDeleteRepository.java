package com.marksandspencer.extractor.repository;


import com.marksandspencer.extractor.domain.persistence.delete.HierCharsDelete;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NodeCharacteristicsDeleteRepository extends MongoRepository<HierCharsDelete, String> {
}
