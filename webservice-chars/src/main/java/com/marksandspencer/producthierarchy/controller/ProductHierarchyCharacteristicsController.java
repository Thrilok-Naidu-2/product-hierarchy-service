package com.marksandspencer.producthierarchy.controller;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.response.NodeCharacteristicsList;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.exception.NoNodeCharacteristicsFoundException;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import javax.validation.Valid;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/producthierarchy", produces = {"application/json"})
public class ProductHierarchyCharacteristicsController {
    private final ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;

    private static final String NODE_TAX_CODES_SCHEMA_JSON_PATH = "/contract/raml/requests/request-details-nodeTaxCodes.schema.json";

    private static final String NODES_TAX_CODES_SCHEMA_JSON_URL  = ProductHierarchyCharacteristicsController.class.getResource(NODE_TAX_CODES_SCHEMA_JSON_PATH).toString();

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

    @RequestMapping(value = "/v1/characteristics/nodeTaxCodes", method = RequestMethod.POST, consumes = {"application/json"}, produces = {"application/json"})
    public ResponseEntity<MessageResponse> updateNodeTaxCodes(@Valid @RequestBody final List<NodeTaxCode> nodeTaxCodes) {

        validateInputJson(nodeTaxCodes);
        validateNodeTaxCodes(nodeTaxCodes);

        return new ResponseEntity<MessageResponse>(productHierarchyCharacteristicsService.updateNodeTaxCodes(nodeTaxCodes), HttpStatus.OK);
    }

    /**
     * Get Product Hierarchy Characteristics Listing.
     * @return {@link NodeCharacteristics}
     */

    @RequestMapping(value = "/v1/characteristics/listing", method = RequestMethod.GET, produces = "application/json")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<NodeCharacteristicsList> getProductHierarchyListing(final Pageable pageable) {
        return new ResponseEntity(new NodeCharacteristicsList((PageImpl<NodeCharacteristics>) productHierarchyCharacteristicsService.getNodeCharacteristicsListing(pageable)), HttpStatus.OK);
    }

    private void validateInputJson(final List<NodeTaxCode> nodeTaxCodes) {
        try {

            final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(nodeTaxCodes, NODES_TAX_CODES_SCHEMA_JSON_URL);
            if (!report.isSuccess()) {
                throw new ValidationException(report.toString());
            }

        } catch (IOException | ProcessingException e) {
            throw new ValidationException("Unable to load json schema", e);
        }
    }

    private void validateNodeTaxCodes(final List<NodeTaxCode> nodeTaxCodes) {

        final List<String> nodes = nodeTaxCodes.stream().map(node -> node.getNodeId()).collect(Collectors.toList());
        final Set<String> duplicateNodes = nodes.stream().filter(i -> Collections.frequency(nodes, i) > 1).collect(Collectors.toSet());

        if (duplicateNodes != null && duplicateNodes.size() >= 1 ) {
            throw new ValidationException("Duplicate NodeIds: " +  Arrays.toString(duplicateNodes.toArray()) + " found in the input request");
        }
    }



}