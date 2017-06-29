package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.DataExtractService;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import com.marksandspencer.dataextract.service.DataExtractorAsync;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;

public class DataExtractServiceImpl implements DataExtractService {

    private final DataExtractStatusHelper statusHelper;

    private final DataExtractorAsync asyncExtractor;

    public DataExtractServiceImpl(
            final DataExtractStatusHelper statusHelper,
            final DataExtractorAsync asyncExtractor) {
        this.statusHelper = statusHelper;
        this.asyncExtractor = asyncExtractor;
    }

    @Override
    public DataExtractStatus extractData() {

        DataExtractStatus dataExtractStatus = statusHelper.getDataExtractStatus();

        if (statusHelper.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtract();
        } else {
            if (statusHelper.isDataExtractionRunning(dataExtractStatus)) {
                //We dont set IN_PROGRESS status in the db but want to indicate it to the client
                //therefore translating the state in this case
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }

        return dataExtractStatus;
    }

    private DataExtractStatus startDataExtract() {
        final DataExtractStatus dataExtractStatus = statusHelper.setExtractionStatus(STARTED);

        asyncExtractor.startFullDataExtractAsync();

        return dataExtractStatus;
    }

}
