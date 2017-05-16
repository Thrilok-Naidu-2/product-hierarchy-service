package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import org.springframework.stereotype.Service;

@Service
public class ProductHierarchyServiceImpl implements ProductHierarchyService {

	private final ProductHierarchyRepository productHierarchyRepository;


	public ProductHierarchyServiceImpl(final ProductHierarchyRepository productHierarchyRepository) {
		this.productHierarchyRepository = productHierarchyRepository;
	}

	// Skeleton
}
