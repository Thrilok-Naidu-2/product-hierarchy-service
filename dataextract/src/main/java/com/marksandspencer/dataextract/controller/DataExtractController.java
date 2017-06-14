package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/producthierarchy/v1", produces = {"application/json"})
public class DataExtractController {

    private final DataExtractService dataExtractService;

    private final CloudBlobService cloudBlobService;

    @Autowired
    public DataExtractController(final DataExtractService dataExtractService, final CloudBlobService cloudBlobService) {
        this.dataExtractService = dataExtractService;
        this.cloudBlobService = cloudBlobService;
    }

    @RequestMapping(value = "/dataextract", method = RequestMethod.GET)
    public ResponseEntity<String> extractData()  {
        String message;

        if (dataExtractService.isDataExtractionRunning()) {
            message = Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE;
        } else {
            if (dataExtractService.needNewExtract()) {
                dataExtractService.extractData();
                message = Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;
            } else {
                final String sasUri = cloudBlobService.getSharedAccessSignatureUriWithPolicy();
                message = sasUri;
            }
        }

        return new ResponseEntity<>(message, HttpStatus.CREATED); //TODO: Should we return this response code in all cases?
    }

}
