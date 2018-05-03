package com.marksandspencer.producthierarchy.controller;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;
import com.marksandspencer.producthierarchy.exception.NoNodeCharacteristicsFoundException;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(value = "/api/producthierarchy", produces = {"application/json"})
public class ProductHierarchyCharacteristicsController {
    private final ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;

    private static final String NODE_TAXCODES_SCHEMA_JSON_PATH = "/contract/raml/requests/request-details-nodeIdTaxCodes.schema.json";

    private static final String NODES_TAXCODES_SCHEMA_JSON_URL  = ProductHierarchyCharacteristicsController.class.getResource(NODE_TAXCODES_SCHEMA_JSON_PATH).toString();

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

    @RequestMapping(value = "/v1/characteristics/nodeIdTaxCodes", method = RequestMethod.POST, consumes = {"application/json"}, produces = {"application/json"})
    public ResponseEntity<MessageResponse> updateNodeIdTaxCodes(@Valid @RequestBody final List<NodeIdTaxCode> nodeIdTaxCodes) {

        validateInputJson(nodeIdTaxCodes);
        validateNodeIdTaxCodes(nodeIdTaxCodes);

        return new ResponseEntity<MessageResponse>(productHierarchyCharacteristicsService.updateNodeIdTaxCodes(nodeIdTaxCodes), HttpStatus.OK);
    }

    private void validateInputJson(final List<NodeIdTaxCode> nodeIdTaxCodes) {
        try {

            final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(nodeIdTaxCodes, NODES_TAXCODES_SCHEMA_JSON_URL);
            if (!report.isSuccess()) {
                throw new ValidationException(report.toString());
            }

        } catch (IOException | ProcessingException e) {
            throw new ValidationException("Unable to load json schema", e);
        }
    }

    private void validateNodeIdTaxCodes(final List<NodeIdTaxCode> nodeIdTaxCodes) {
        if (nodeIdTaxCodes == null || nodeIdTaxCodes.isEmpty()) {
            throw new ValidationException("No Node Id TaxCodes are present in the request");
        }
    }



}