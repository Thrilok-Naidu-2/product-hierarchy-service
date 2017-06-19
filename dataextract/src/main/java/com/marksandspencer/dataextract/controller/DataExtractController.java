package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.reponse.DataExtractResponse;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/producthierarchy/v1")
public class DataExtractController {

    private final DataExtractService dataExtractService;

    private final ResponseBuilder responseBuilder;

    @Autowired
    public DataExtractController(final DataExtractService dataExtractService, final ResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }

    @RequestMapping(value = "/dataextract", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> extractData()  {
        DataExtractResponse dataExtractResponse;
        HttpStatus statusCode;

        if (dataExtractService.isDataExtractionRunning()) {
            dataExtractResponse = responseBuilder.createInProgressReponse();
            statusCode = HttpStatus.ACCEPTED;
        } else {
            if (dataExtractService.needNewExtract()) {
                dataExtractService.extractData();
                dataExtractResponse = responseBuilder.createStartedReponse();
                statusCode = HttpStatus.ACCEPTED;
            } else {
                dataExtractResponse = responseBuilder.createCompletedReponse();
                statusCode = HttpStatus.CREATED;
            }
        }

        return new ResponseEntity<>(dataExtractResponse, statusCode);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(final Throwable throwable) {
        DataExtractResponse dataExtractResponse = responseBuilder.createErrorReponse(throwable);
        return new ResponseEntity<>(dataExtractResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
