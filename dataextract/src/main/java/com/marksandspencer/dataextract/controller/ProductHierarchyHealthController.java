package com.marksandspencer.dataextract.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/actuator/producthierarchy/dex", produces = {"application/json"})
public class ProductHierarchyHealthController {

    @RequestMapping(value = "/health", method = RequestMethod.GET)
    public ResponseEntity<Object> getHealth() {
        return new ResponseEntity("{\"status\":\"UP\"}", HttpStatus.OK);

    }

    @RequestMapping(value = "/health/readiness", method = RequestMethod.GET)
    public ResponseEntity<Object> getHealthReadiness() {
        return new ResponseEntity("{\"status\":\"UP\"}", HttpStatus.OK);

    }
    //TODO: Remove this controller while doing springBoot upgrade and update the management.endpoints.web.base-path to /actuator/producthierarchy/dex
}
