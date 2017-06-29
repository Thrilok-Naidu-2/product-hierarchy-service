package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.service.CommonDataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/producthierarchy/v1")
public class CharacteristicsExtractController {

    private final CommonDataExtractService dataExtractService;

    private final CommonResponseBuilder responseBuilder;

    @Autowired
    public CharacteristicsExtractController(
            @Qualifier("nodeCharacteristicsDataExtractService") CommonDataExtractService dataExtractService,
            @Qualifier("nodeCharacteristicsResponseBuilder") CommonResponseBuilder responseBuilder) {
        this.dataExtractService = dataExtractService;
        this.responseBuilder = responseBuilder;
    }

    @RequestMapping(value = "characteristics/dataextract", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtract()  {

        DataExtractStatus dataExtractStatus = dataExtractService.extractData();

        DataExtractResponse response = responseBuilder.createResponse(dataExtractStatus);
        HttpStatus statusCode = responseBuilder.selectStatusCode(dataExtractStatus);

        return new ResponseEntity<>(response, statusCode);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<DataExtractResponse> genericExceptionHandler(Throwable throwable) {
        DataExtractResponse dataExtractResponse = responseBuilder.createErrorReponse(throwable);
        return new ResponseEntity<>(dataExtractResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
