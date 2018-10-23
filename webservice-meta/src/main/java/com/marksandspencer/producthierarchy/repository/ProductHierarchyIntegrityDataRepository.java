package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyIntegrityData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;


/**
 * This class is the list of mongo queries that return ProductHierarchy objects.
 * NOTE: The @Query annotations will stop working if the attribute name changes in the database.
 */
@Repository
public interface ProductHierarchyIntegrityDataRepository extends MongoRepository<ProductHierarchyIntegrityData, String> {


	ProductHierarchyIntegrityData findByFromDateAndToDate(LocalDate dateFrom, LocalDate dateTo);
}
