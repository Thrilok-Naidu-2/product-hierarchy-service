package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

@Component
public class StatusChecker {

    @Value("${blob.extractInterval}")
    private int extractInterval;

    private final ExtractUtility extractUtility;

    @Autowired
    public StatusChecker(ExtractUtility extractUtility) {
        this.extractUtility = extractUtility;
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

    private boolean hasExpired(DataExtractStatus dataExtractStatus) {
        final Instant lastExtractDateTime = dataExtractStatus.getExtractTime();
        final Instant currentDate = extractUtility.getCurrentTime();

        return ChronoUnit.HOURS.between(lastExtractDateTime, currentDate) >= extractInterval;
    }

}
