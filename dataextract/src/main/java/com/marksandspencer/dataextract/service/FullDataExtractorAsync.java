package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.ExtractStatus;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.CommonExtractUtility;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;

public class FullDataExtractorAsync<T, K extends Serializable> {

    private final MongoRepository<T, K> repository;

    private final BlobManager blobManager;

    private final CommonExtractUtility extractUtility;

    private final CommonDataExtractStatusHelper statusHelper;

    public FullDataExtractorAsync(
            final MongoRepository<T, K> repository,
            final BlobManager blobManager,
            final CommonExtractUtility extractUtility,
            final CommonDataExtractStatusHelper statusHelper) {
        this.repository = repository;
        this.blobManager = blobManager;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
    }

    @Async
    public Future<String> startDataExtractAsync() {
        try {
            Thread.sleep(20000);
            final List<T> entities = repository.findAll();
            final String jsonExtract = extractUtility.createJsonFile(entities);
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
