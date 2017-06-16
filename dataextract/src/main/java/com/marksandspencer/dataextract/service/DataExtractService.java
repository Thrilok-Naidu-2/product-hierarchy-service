package com.marksandspencer.dataextract.service;

import java.util.concurrent.Future;

public interface DataExtractService {

    Future<String> extractData();

    boolean isDataExtractionRunning();

    boolean needNewExtract();
}
