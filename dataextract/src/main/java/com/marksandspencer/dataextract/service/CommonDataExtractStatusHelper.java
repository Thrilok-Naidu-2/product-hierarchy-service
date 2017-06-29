package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

public class CommonDataExtractStatusHelper {

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final ExtractTimeUtils extractTimeUtils;

    private final int extractInterval;

    private final String extractName;

    public CommonDataExtractStatusHelper(DataExtractStatusRepository dataExtractStatusRepository, ExtractTimeUtils extractTimeUtils, int extractInterval, String extractName) {
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.extractTimeUtils = extractTimeUtils;
        this.extractInterval = extractInterval;
        this.extractName = extractName;
    }

    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(extractName);
    }

    public DataExtractStatus setExtractionStatus(final ExtractStatus status) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(extractName, null, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(extractTimeUtils.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }

    public boolean isDataExtractionRunning(final DataExtractStatus dataExtractStatus) {
        return dataExtractStatus != null && (STARTED == dataExtractStatus.getExtractStatus() || IN_PROGRESS == dataExtractStatus.getExtractStatus());
    }

    public boolean needNewExtract(final DataExtractStatus dataExtractStatus) {
        if (dataExtractStatus == null) {
            return true;
        }

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED:
            case IN_PROGRESS: {
                return false;
            }
            case COMPLETED: {
                return hasExpired(dataExtractStatus);
            }
            case FAILED: {
                return true;
            }
            default: {
                throw new IllegalArgumentException("Unexpected extract status: " + extractStatus);
            }
        }
    }

    private boolean hasExpired(final DataExtractStatus dataExtractStatus) {
        final Instant lastExtractDateTime = dataExtractStatus.getExtractTime();
        final Instant currentDate = extractTimeUtils.getCurrentTime();

        return ChronoUnit.HOURS.between(lastExtractDateTime, currentDate) >= extractInterval;
    }

}
