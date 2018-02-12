package com.marksandspencer.dataextract.service;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.exception.NoExtractCreatedException;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.Future;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;

public class DataExtractorAsync<T, V> {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final MongoRepository<T, ? extends Serializable> repository;

    private final BlobManager blobManager;

    private final ExtractUtility extractUtility;

    private final DataExtractStatusHelper statusHelper;

    private final PostQueryEntityProcessor<T, V> postQueryEntityProcessor;

    public DataExtractorAsync(
            final MongoRepository<T, ? extends Serializable> repository,
            final BlobManager blobManager,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper) {
        this(repository, blobManager, extractUtility, statusHelper, null);
    }

    public DataExtractorAsync(
            final MongoRepository<T, ? extends Serializable> repository,
            final BlobManager blobManager,
            final ExtractUtility extractUtility,
            final DataExtractStatusHelper statusHelper,
            final PostQueryEntityProcessor<T, V> postQueryEntityProcessor) {
        this.repository = repository;
        this.blobManager = blobManager;
        this.extractUtility = extractUtility;
        this.statusHelper = statusHelper;
        this.postQueryEntityProcessor = postQueryEntityProcessor;
    }

    @Async
    public Future<String> startFullDataExtractAsync() {
        //Please note that the STARTED status need to be set by the client before calling this method.
        //The reason is to be able to return the right status and timing information in the response to the client
        //that would not be easily achievable if the status is set in this method.
        try {
            logger.debug("Getting all documents for extract");
            List<T> entities = repository.findAll();

            List<V> processedEntities = postQueryEntityProcessor != null ? postQueryEntityProcessor.process(entities) : (List<V>) entities;

            logger.debug("Creating JSON file for extract");
            String jsonExtract = extractUtility.createJsonFile(processedEntities);

            logger.debug("Uploading JSON file to blob store");
            blobManager.uploadFile(jsonExtract);

            logger.debug("Setting extract status to " + COMPLETED);
            statusHelper.setExtractionStatus(COMPLETED);
        } catch (Throwable throwable) {
            logger.error("Extraction failed for `" + statusHelper.getExtractName() + "`", throwable);

            logger.debug("Setting extract status to " + FAILED);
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
            logger.debug("Setting extract status to " + status);
            statusHelper.setExtractionStatus(status);
        } catch (Throwable throwable) {
            logger.warn("Failed to set extract status to `" + status + "` for extract `" + statusHelper.getExtractName() + "`");
        }
    }

}
