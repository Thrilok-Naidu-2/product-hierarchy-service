package com.marksandspencer.producthierarchy.controller;



import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created by b8569616_Sachin_Shetty on 10/05/2017.
 */

@RestController
@RequestMapping(value = "/api/producthierarchy", produces = {"application/json", "application/xml"})
public class ProductHierarchyController {


    @RequestMapping(value = "/v1/products/{productId}", method = RequestMethod.GET)
    public ResponseEntity getNodeValuesByProductId(@PathVariable final String productId) {
        //To be changed as per requirement
        return new ResponseEntity( HttpStatus.OK);
    }

}
