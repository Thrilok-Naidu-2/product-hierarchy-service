package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.exception.NoNodeCharacteristicsFoundException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/producthierarchy", produces = {"application/json"})
public class ProductHierarchyCharacteristicsController {
    private final ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;

    @Autowired
    public ProductHierarchyCharacteristicsController(final ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService) {
        this.productHierarchyCharacteristicsService = productHierarchyCharacteristicsService;
    }

    @RequestMapping(value = "/v1/characteristics/{nodeID}", method = RequestMethod.GET)
    public ResponseEntity<String> getCharacteristicsForNode(@PathVariable final String nodeID) {
        final NodeCharacteristics nodeCharacteristics = productHierarchyCharacteristicsService.getNodeCharacteristicsByID(nodeID);

        if (nodeCharacteristics == null) {
            throw new NoNodeCharacteristicsFoundException("Unknown node ID '" + nodeID + "'.");
        }

        return new ResponseEntity(nodeCharacteristics, HttpStatus.OK);
    }
}