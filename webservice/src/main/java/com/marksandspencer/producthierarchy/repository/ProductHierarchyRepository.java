package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.ProductHierarchy;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductHierarchyRepository extends PagingAndSortingRepository<ProductHierarchy, String> {

    //Just a Skeleton

}
