package com.marksandspencer.producthierarchy.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/actuator/producthierarchy", produces = {"application/json"})
public class ProductHierarchyHealthController {

    @RequestMapping(value = "/health/readiness", method = RequestMethod.GET)
    public ResponseEntity<Object> getHealth() {
        return new ResponseEntity("{\"status\":\"UP\"}", HttpStatus.OK);

    }
}


