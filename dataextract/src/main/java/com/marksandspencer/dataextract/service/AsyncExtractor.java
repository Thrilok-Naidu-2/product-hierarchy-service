package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.repository.ProductHierarchyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;

@Service
public class AsyncExtractor {

    private final ProductHierarchyRepository productHierarchyRepository;

    private final BlobManager blobManager;

    private final ExtractUtility extractUtility;

    private final DataExtractStatusHelper statusHelper;

    @Autowired
    public AsyncExtractor(
            final ProductHierarchyRepository productHierarchyRepository,
            @Qualifier("productHierarchyBlobManager") final BlobManager blobManager,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper) {
        this.productHierarchyRepository = productHierarchyRepository;
        this.blobManager = blobManager;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
    }

    @Async
    public Future<String> startDataExtractAsync() {
        try {
            final List<ProductHierarchyNode> productHierarchyNodes = productHierarchyRepository.findAll();
            final String jsonExtract = extractUtility.createJsonFile(productHierarchyNodes);
            blobManager.uploadFile(jsonExtract);
            statusHelper.setExtractionStatus(COMPLETED);
        } catch (Throwable throwable) {
            setExtractionStatusIgnoreError(FAILED);
            throw new NoExtractCreatedException(throwable.getMessage());
        }
        return new AsyncResult<>("");
    }

    /**
     * Attempts to save the status but ignores any kind of exception in case of failure.
     * Should be used only when trying to save the state for a previous error
     * and therefore enough to report the original error.
     */
    private void setExtractionStatusIgnoreError(final ExtractStatus status) {
        try {
            statusHelper.setExtractionStatus(status);
        } catch (Throwable throwable) {
            //TODO: logging could be useful (once we agree on a logging policy), but exception should not bubble up from this method
        }
    }

}
