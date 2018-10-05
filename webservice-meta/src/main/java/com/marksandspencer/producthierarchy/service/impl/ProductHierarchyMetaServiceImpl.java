package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyIntegrityData;
import com.marksandspencer.producthierarchy.domain.response.ProductHierarchyCountResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.response.SourceTransactionIds;
import com.marksandspencer.producthierarchy.domain.enums.InterfaceType;
import com.marksandspencer.producthierarchy.exception.NoInterfaceTypeFoundException;
import com.marksandspencer.producthierarchy.helper.DataReconciliationHelper;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyIntegrityDataRepository;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyMetaService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;

@Service
public class ProductHierarchyMetaServiceImpl implements ProductHierarchyMetaService {

	public static final String COMPLETED = "Completed";

	public static final String STARTED = "Started";

	private final ProductHierarchyRepository productHierarchyRepository;

	private final ProductHierarchyIntegrityDataRepository productHierarchyIntegrityDataRepository;

	private final Log logger = LogFactory.getLog(getClass());

	public ProductHierarchyMetaServiceImpl(final ProductHierarchyRepository productHierarchyRepository, final ProductHierarchyIntegrityDataRepository productHierarchyIntegrityDataRepository) {
		this.productHierarchyRepository = productHierarchyRepository;
		this.productHierarchyIntegrityDataRepository = productHierarchyIntegrityDataRepository;
	}

	@Override
	public ProductHierarchyCountResponse getProductHierarchyCount(String interfaceType) {
        String productHierarchyInterface = InterfaceType.I0160.value();
        if (!(interfaceType.equals(productHierarchyInterface))) {
            throw new NoInterfaceTypeFoundException("Invalid interface Type provided for supplier " + interfaceType);

        }
		return new ProductHierarchyCountResponse(productHierarchyIntegrityDataRepository.countByInterfaceType(interfaceType));
	}

	/*
	* This method will read the IDoc Numbers from CSV , compare the same with list retrieved data.
	* Then save the comparison results to separate collection
	* */
	@Override
	public ProductHierarchyIntegrityData reconcileProductHierarchyData(final String fromDate, final String toDate, final MultipartFile multipartFile) throws ParseException, IOException {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate dateFrom = LocalDate.parse(fromDate, formatter);
		LocalDate dateTo = LocalDate.parse(toDate, formatter);
		logger.debug("reconcileProductHierarchyData for " + dateFrom + " - " + dateTo);
		ProductHierarchyIntegrityData productHierarchyIntegrityData = productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo);
		if (productHierarchyIntegrityData != null) {
			logger.debug("productHierarchyIntegrityData already present in productHierarchy admin document for " + dateFrom + " - " + dateTo);
			return productHierarchyIntegrityData;
		}
		productHierarchyIntegrityData = new ProductHierarchyIntegrityData(dateFrom, dateTo, null, null, STARTED);
		productHierarchyIntegrityDataRepository.save(productHierarchyIntegrityData);
		startDataIntegrityCheckAsync(productHierarchyIntegrityData, multipartFile);
		return productHierarchyIntegrityData;
	}

	@Override
	public ProductHierarchyIntegrityData getProductHierarchyIntegrityDataForDateRange(final String fromDate, final String toDate) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate dateFrom = LocalDate.parse(fromDate, formatter);
		LocalDate dateTo = LocalDate.parse(toDate, formatter);
        System.out.println("dateFrom\t" + dateFrom + "\tdateTo" + dateTo);
        System.out.println("count ph integrity..." + productHierarchyIntegrityDataRepository.count());
        //System.out.println("repsonse ........" + productHierarchyIntegrityDataRepository.findById("WMATGRP01_0000001261205624"));
		return productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo);
	}

	@Async
	@Override
	public AsyncResult<ProductHierarchyIntegrityData> startDataIntegrityCheckAsync(ProductHierarchyIntegrityData productHierarchyIntegrityData, final MultipartFile multipartFile) {
		try {
			List<String> sourceTransactionIds = new ArrayList<String>();
			List<String> presentInCsvNotInDb = new ArrayList<String>();
			List<String> presentInDbNotInCsv = new ArrayList<String>();

			final ExecutorService executor = newFixedThreadPool(10);
			executor.execute(() -> {
				try {
					compareData(productHierarchyIntegrityData, multipartFile, sourceTransactionIds, presentInCsvNotInDb, presentInDbNotInCsv);
				} catch (IOException e) {
					logger.error("exception occured while running comparison " + e.getMessage());
					productHierarchyIntegrityData.setStatus(e.getMessage());
				}
			});

		} catch (Throwable throwable) {
			productHierarchyIntegrityDataRepository.delete(productHierarchyIntegrityData);
			productHierarchyIntegrityData.setStatus(throwable.getMessage());
			logger.error("exception occured while executing threads " + throwable.getMessage());
		}
		return new AsyncResult<ProductHierarchyIntegrityData>(productHierarchyIntegrityData);
	}

	private void compareData(final ProductHierarchyIntegrityData productHierarchyIntegrityData, final MultipartFile multipartFile, final List<String> sourceTransactionIds, final List<String> presentInCsvNotInDb, final List<String> presentInDbNotInCsv) throws IOException {
		List<String> iDocNumberList = DataReconciliationHelper.getCSVContents(multipartFile);
		iDocNumberList.sort(null);
		List<SourceTransactionIds> productHierarchyList = productHierarchyRepository.findSourceTransactionIdsBetweenDates(productHierarchyIntegrityData.getFromDate(), productHierarchyIntegrityData.getToDate());
		productHierarchyList.forEach(productHierarchy -> {
			sourceTransactionIds.add(productHierarchy.getSourceTransactionId());
		});
		logger.debug(" db contents size " + sourceTransactionIds.size());
		logger.debug(" csv contents size " + sourceTransactionIds.size());
		DataReconciliationHelper.compareSortedLists(
				iDocNumberList, sourceTransactionIds,
				presentInCsvNotInDb, presentInDbNotInCsv);

		productHierarchyIntegrityData.setAdditionalIDocsInCSV(presentInCsvNotInDb);
		productHierarchyIntegrityData.setAdditionalIDocsInDB(presentInDbNotInCsv);

		logger.debug(" presentInCsvNotInDb contents size " + presentInCsvNotInDb.size());
		logger.debug(" presentInDbNotInCsv contents size " + presentInDbNotInCsv.size());

		productHierarchyIntegrityData.setStatus(COMPLETED);
		productHierarchyIntegrityDataRepository.save(productHierarchyIntegrityData);
	}
}

