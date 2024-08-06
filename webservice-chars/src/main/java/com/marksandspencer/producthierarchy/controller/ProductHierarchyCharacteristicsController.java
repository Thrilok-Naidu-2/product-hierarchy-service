package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.NodeCharacteristicsList;
import com.marksandspencer.producthierarchy.exception.NoNodeCharacteristicsFoundException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import static io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY;

@RestController
@RequestMapping(value = "/api/producthierarchy", produces = {"application/json"})
public class ProductHierarchyCharacteristicsController {
    private final ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;


    @Autowired
    public ProductHierarchyCharacteristicsController(final ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService) {
        this.productHierarchyCharacteristicsService = productHierarchyCharacteristicsService;
    }

    @Operation(summary = "This will return thr details of the characterisitics hierarchy with Node Id value")
    @RequestMapping(value = "/v1/characteristics/{nodeID}", method = RequestMethod.GET)
    public ResponseEntity<String> getCharacteristicsForNode(@PathVariable final String nodeID) {
        final NodeCharacteristics nodeCharacteristics = productHierarchyCharacteristicsService.getNodeCharacteristicsByID(nodeID);

        if (nodeCharacteristics == null) {
            throw new NoNodeCharacteristicsFoundException("Unknown node ID '" + nodeID + "'.");
        }

        return new ResponseEntity(nodeCharacteristics, HttpStatus.OK);
    }

    /**
     * Get Product Hierarchy Characteristics Listing.
     *
     * @return {@link NodeCharacteristics}
     */

    @Operation(summary = "This will return a list of all the hierarchy and characteristics with some key attributes and the hypermedia for paging.")
    @RequestMapping(value = "/v1/characteristics/listing", method = RequestMethod.GET, produces = "application/json")
    @Parameters({
            @Parameter(schema = @Schema(implementation = Integer.class), in = QUERY,
                    description  = "Results page you want to retrieve (0..N)"),
            @Parameter(schema = @Schema(implementation = Integer.class), in = QUERY,
                    description  = "Number of records per page."),
            @Parameter(schema = @Schema(implementation = String.class), in = QUERY,
                    description  = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")
            })
    public ResponseEntity<NodeCharacteristicsList> getProductHierarchyListing(final Pageable pageable) {
        return new ResponseEntity<>(new NodeCharacteristicsList((PageImpl<NodeCharacteristics>) productHierarchyCharacteristicsService.getNodeCharacteristicsListing(pageable)), HttpStatus.OK);
    }
}