package com.marksandspencer.dataextract.repository;

import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchyNode, String> {

	@Query(value = "{leafNode : true}")
	List<ProductHierarchyNode> findAll();
}
