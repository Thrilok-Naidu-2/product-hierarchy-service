package com.marksandspencer.dataextract.service.impl;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.helper.StatusChecker;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;

@Service
public class DataExtractServiceImpl implements DataExtractService {

    private final ProductHierarchyRepository productHierarchyRepository;

    private final DataExtractStatusRepository dataExtractStatusRepository;

    private final CloudBlobService cloudBlobService;

    private final ExtractUtility extractUtility;

    private final StatusChecker statusChecker;

    @Autowired
    public DataExtractServiceImpl(
            final ProductHierarchyRepository productHierarchyRepository,
            final DataExtractStatusRepository dataExtractStatusRepository,
            final CloudBlobService cloudBlobService,
            final ExtractUtility extractUtility,
            final StatusChecker statusChecker) {
        this.productHierarchyRepository = productHierarchyRepository;
        this.dataExtractStatusRepository = dataExtractStatusRepository;
        this.cloudBlobService = cloudBlobService;
        this.extractUtility = extractUtility;
        this.statusChecker = statusChecker;
    }

    @Override
    public DataExtractStatus extractData() {

        DataExtractStatus dataExtractStatus = getStatus();

        if (statusChecker.needNewExtract(dataExtractStatus)) {
            dataExtractStatus = startDataExtract();
        } else {
            if (statusChecker.isDataExtractionRunning(dataExtractStatus)) {
                //We dont set IN_PROGRESS status in the db but want to indicate it to the client
                //therefore translating the state in this case
                dataExtractStatus.setExtractStatus(IN_PROGRESS);
            }
        }

        return dataExtractStatus;
    }

    public DataExtractStatus startDataExtract() {
        DataExtractStatus dataExtractStatus = setExtractionStatus(STARTED);

        startDataExtractAsync();

        return dataExtractStatus;
    }

    @Async
    public Future<String> startDataExtractAsync() {
        try {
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

    private List<ProductHierarchyNode> getProductHierarchyNodes() {
        final List<ProductHierarchyNode> productHierarchyNodes = productHierarchyRepository.findAll();
        return productHierarchyNodes;
    }

    private DataExtractStatus getStatus() {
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

    private DataExtractStatus setExtractionStatus(final ExtractStatus status) {
        DataExtractStatus dataExtractStatus = getStatus();
        if (dataExtractStatus == null) {
            dataExtractStatus = new DataExtractStatus(Constant.EXTRACT_NAME, null, null);
        }
        dataExtractStatus.setExtractStatus(status);
        dataExtractStatus.setExtractTime(extractUtility.getCurrentTime());

        dataExtractStatusRepository.save(dataExtractStatus);

        return dataExtractStatus;
    }
}
