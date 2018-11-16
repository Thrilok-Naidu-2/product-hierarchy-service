package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyIntegrityData;
import com.marksandspencer.producthierarchy.domain.response.ProductHierarchyCountResponse;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;

public interface ProductHierarchyMetaService {

	ProductHierarchyCountResponse getProductHierarchyCount();

	/**
	 * This method will return ProductHierarchyIntegrityData after running reconciliation.
	 * @param fromdate accepts date in dd-mm-yyyy, throws ParseException
	 * @param todate accepts date in dd-mm-yyyy, throws ParseException
	 * @param file multipart file, throws IOException
	 * */
	ProductHierarchyIntegrityData reconcileProductHierarchyData(String fromdate, String todate, MultipartFile file) throws IOException, ParseException;

	/**
	 * This method will return ProductHierarchyIntegrityData by searching with criteria.
	 * @param fromdate accepts date in dd-mm-yyyy, throws ParseException
	 * @param todate accepts date in dd-mm-yyyy, throws ParseException
	 * */
	ProductHierarchyIntegrityData getProductHierarchyIntegrityDataForDateRange(String fromdate, String todate);

	/**
	 * This method will run the reconciliation process asynchronously using ExecutorService.
	 * @param productHierarchyIntegrityData with fromDate and toDate
	 * @param multipartFile multipart file
	 * */
	AsyncResult<ProductHierarchyIntegrityData> startDataIntegrityCheckAsync(ProductHierarchyIntegrityData productHierarchyIntegrityData, MultipartFile multipartFile);
}
