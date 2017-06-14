package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.ProductHierarchyNode;

import java.util.List;
import java.util.concurrent.Future;

public interface DataExtractService {

    List<ProductHierarchyNode> getProductHierarchyNodes();

    Future<String> extractData();

    boolean isDataExtractionRunning();

    boolean getLatestExtract();
}
