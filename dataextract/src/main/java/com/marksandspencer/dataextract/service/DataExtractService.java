package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.DataExtractStatus;

import java.util.concurrent.Future;

public interface DataExtractService {

    DataExtractStatus getDataExtractStatus();

    Future<String> extractData();

    boolean isDataExtractionRunning();

    boolean needNewExtract();
}
