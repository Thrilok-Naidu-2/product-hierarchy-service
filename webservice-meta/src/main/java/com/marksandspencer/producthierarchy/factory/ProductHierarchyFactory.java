package com.marksandspencer.producthierarchy.factory;


import com.marksandspencer.producthierarchy.domain.ProductHierarchy;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyIntegrityData;
import com.marksandspencer.producthierarchy.domain.wrappers.response.SourceTransactionIds;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class ProductHierarchyFactory {

	private static final String DEFAULT_NODE_ID = "1234";

	/**
	 * Default ProductHierarchy.
	 *
	 * @return default mock productHierarchy object
	 */
	public static ProductHierarchy getProductHierarchy() {
		return getProductHierarchy(DEFAULT_NODE_ID);
	}

	/**
	 * The fields of ProductHierarchy with mock data added in.
	 *
	 * @return mocked productHierarchy object
	 */

	private static ProductHierarchy getProductHierarchy(final String nodeId) {
		final ProductHierarchy productHierarchy = new ProductHierarchy();
		productHierarchy.setNodeId(nodeId);
		productHierarchy.setParentProductId("1-2-1");
		productHierarchy.setStatus("01");
		productHierarchy.setLastUpdatedSource(getFormattedTimestamp());
		productHierarchy.setSuspendedDate(LocalDate.of(2016, Month.SEPTEMBER, 27));
		return productHierarchy;
	}

	private static Instant getFormattedTimestamp() {
		return Instant.now();
	}


	public static List<SourceTransactionIds> getSourceTransactionIds() {
		final List<SourceTransactionIds> transactionIdsList = new ArrayList<>();
		final SourceTransactionIds sourceTransactionIds1 = new SourceTransactionIds();
		final SourceTransactionIds sourceTransactionIds2 = new SourceTransactionIds();
		sourceTransactionIds1.setSourceTransactionId("0000001641373308");
		sourceTransactionIds1.setTotal(32L);
		sourceTransactionIds2.setSourceTransactionId("0000001643171231");
		sourceTransactionIds2.setTotal(25L);
		transactionIdsList.add(sourceTransactionIds1);
		transactionIdsList.add(sourceTransactionIds2);
		return transactionIdsList;
	}

	public static ProductHierarchyIntegrityData getProductHierarchyIntegrityData() {
		final String fromDateStr = "28-05-2018";
		final String toDateStr = "29-05-2018";
		final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);
		final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);
		List<String> presentInCSVnotInDB = new ArrayList<String>();
		presentInCSVnotInDB.add("0000001643171231");
		List<String> presentInDBnotInCSV = new ArrayList<String>();
		presentInDBnotInCSV.add("0000001641373308");
		return new ProductHierarchyIntegrityData(dateFrom, dateTo, presentInDBnotInCSV, presentInCSVnotInDB, "Completed");

	}

	public static ProductHierarchyIntegrityData getProductHierarchyIntegrityDataStarted() {
		final String fromDateStr = "28-05-2018";
		final String toDateStr = "29-05-2018";
		final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);
		final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);
		List<String> presentInCSVnotInDB = new ArrayList<String>();
		List<String> presentInDBnotInCSV = new ArrayList<String>();
		return new ProductHierarchyIntegrityData(dateFrom, dateTo, presentInDBnotInCSV, presentInCSVnotInDB, "Started");

	}



	public static List<ProductHierarchyIntegrityData> getProductHierarchyIntegrityDataList() {
		List<ProductHierarchyIntegrityData> list = new ArrayList<>();
		list.add(getProductHierarchyIntegrityData());
		return list;
	}
}
