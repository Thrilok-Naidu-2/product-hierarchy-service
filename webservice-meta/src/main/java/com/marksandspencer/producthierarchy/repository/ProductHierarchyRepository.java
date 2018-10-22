package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.ProductHierarchy;
import com.marksandspencer.producthierarchy.domain.wrappers.response.SourceTransactionIds;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * This class is the list of mongo queries that return ProductHierarchy objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchy, String>, ProductHierarchyRepositoryDistinct {

	@Query(value = "{?0 : {$gte : ?1 , $lt : ?2 }}")
	List<SourceTransactionIds> findSourceTransactionIdsForDateRange(String lastUpdated, String from, String to);
}
