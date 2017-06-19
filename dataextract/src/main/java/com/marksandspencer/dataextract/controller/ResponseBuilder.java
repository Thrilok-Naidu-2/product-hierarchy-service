package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.reponse.CompletedResponse;
import com.marksandspencer.dataextract.domain.reponse.ErrorResponse;
import com.marksandspencer.dataextract.domain.reponse.InProgressResponse;
import com.marksandspencer.dataextract.domain.reponse.ResponseStatus;
import com.marksandspencer.dataextract.helper.ExtractUtility;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ResponseBuilder {

    private final ExtractUtility extractUtility;

    private final DataExtractService dataExtractService;

    private final CloudBlobService cloudBlobService;

    @Autowired
    public ResponseBuilder(ExtractUtility extractUtility, DataExtractService dataExtractService, CloudBlobService cloudBlobService) {
        this.extractUtility = extractUtility;
        this.dataExtractService = dataExtractService;
        this.cloudBlobService = cloudBlobService;
    }

    public InProgressResponse createStartedReponse() {

        Instant startedAt = extractUtility.getCurrentTime(); //TODO: this is not the same that is in the persisted status document (impleneted this way only for MVP). It can cause minor confusion. Consider if needs to be improved.

        Instant expectedAt = extractUtility.getExpectedTime(startedAt);

        InProgressResponse response = new InProgressResponse(ResponseStatus.STARTED, getSasUrl(), Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE, startedAt, expectedAt);

        return response;
    }

    public InProgressResponse createInProgressReponse() {

        //TODO: there can be race condition here if the extraction is completed by the time when retrieved here. Only MPV imlplementation, needs to be improved later.
        DataExtractStatus dataExtractStatus = dataExtractService.getDataExtractStatus();

        if (dataExtractStatus == null) {
            throw new IllegalStateException("Data extract status could not be retrieved while in progress.");
        }

        Instant startedAt = dataExtractStatus.getExtractTime();

        Instant expectedAt = extractUtility.getExpectedTime(startedAt);

        InProgressResponse response = new InProgressResponse(ResponseStatus.IN_PROGRESS, getSasUrl(), Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE, startedAt, expectedAt);

        return response;
    }

    public CompletedResponse createCompletedReponse() {
        DataExtractStatus dataExtractStatus = dataExtractService.getDataExtractStatus();

        if (dataExtractStatus == null) {
            throw new IllegalStateException("Data extract status could not be retrieved.");
        }

        Instant createdAt = dataExtractStatus.getExtractTime();

        Instant expiresAt = extractUtility.getExpiryTime(createdAt);

        CompletedResponse response = new CompletedResponse(ResponseStatus.COMPLETED, getSasUrl(), createdAt, expiresAt);

        return response;
    }

    public ErrorResponse createErrorReponse(final Throwable throwable) {
        return new ErrorResponse(ResponseStatus.ERROR, throwable.getMessage());
    }

    private String getSasUrl() {
        return cloudBlobService.getSharedAccessSignatureUriWithPolicy();
    }

}
