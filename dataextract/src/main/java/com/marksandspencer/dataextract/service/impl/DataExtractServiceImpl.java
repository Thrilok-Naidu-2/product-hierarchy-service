package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

@Service
public class DataExtractServiceImpl implements DataExtractService {

    private final ProductHierarchyRepository productHierarchyRepository;

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final CloudBlobService cloudBlobService;

    private final ExtractUtility extractUtility;

    @Value("${blob.extractInterval}")
    private int extractInterval;

    @Autowired
    public DataExtractServiceImpl(
            final ProductHierarchyRepository productHierarchyRepository,
            final DataExtractStatusRepository dataExtractStatusRepository,
            final CloudBlobService cloudBlobService,
            final ExtractUtility extractUtility) {
        this.productHierarchyRepository = productHierarchyRepository;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.cloudBlobService = cloudBlobService;
        this.extractUtility = extractUtility;
    }

    @Async
    @Override
    public Future<String> extractData() {
        try {
            setExtractionStatus(STARTED);
            final List<ProductHierarchyNode> productHierarchyNodes = getProductHierarchyNodes();
            final String jsonExtract = extractUtility.createJsonFile(productHierarchyNodes);
            cloudBlobService.uploadDataExtract(jsonExtract);
            setExtractionStatus(COMPLETED);

        } catch (Throwable throwable) {
            setExtractionStatusIgnoreError(FAILED);
            throw new NoExtractCreatedException(throwable.getMessage());
        }
        return new AsyncResult<>("");
    }

    @Override
    public boolean isDataExtractionRunning() {
        final DataExtractStatus dataExtractStatus = getDataExtractStatus();

        return dataExtractStatus != null && STARTED == dataExtractStatus.getExtractStatus();
    }

    @Override
    public boolean needNewExtract() {
        final DataExtractStatus dataExtractStatus = getDataExtractStatus();

        if (dataExtractStatus == null) {
            return true;
        }

        final ExtractStatus extractStatus = dataExtractStatus.getExtractStatus();

        switch (extractStatus) {
            case STARTED: {
                return false;
            }
            case COMPLETED: {
                return hasExpired(dataExtractStatus);
            }
            case FAILED:
            default: {
                return true;
            }
        }
    }

    private boolean hasExpired(DataExtractStatus dataExtractStatus) {
        final Instant lastExtractDateTime = dataExtractStatus.getExtractTime();
        final Instant currentDate = extractUtility.getCurrentTime();

        return ChronoUnit.HOURS.between(lastExtractDateTime, currentDate) >= extractInterval;
    }

    private List<ProductHierarchyNode> getProductHierarchyNodes() {
        final List<ProductHierarchyNode> productHierarchyNodes = productHierarchyRepository.findAll();
        return productHierarchyNodes;
    }

    @Override
    public DataExtractStatus getDataExtractStatus() {
        return dataExtractStatusRepository.findByExtractName(Constant.EXTRACT_NAME);
    }

    /**
     * Attempts to save the status but ignores any kind of exception in case of failure.
     * Should be used only when trying to save the state for a previous error
     * and therefore enough to report the original error.
     */
    private void setExtractionStatusIgnoreError(final ExtractStatus status) {
        try {
            setExtractionStatus(status);
        } catch (Throwable throwable) {
            //TODO: logging could be useful (once we agree on a logging policy), but exception should not bubble up from this method
        }
    }

    private void setExtractionStatus(final ExtractStatus status) {
        DataExtractStatus dataExtractStatus = getDataExtractStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(Constant.EXTRACT_NAME, null, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(extractUtility.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);
    }
}
