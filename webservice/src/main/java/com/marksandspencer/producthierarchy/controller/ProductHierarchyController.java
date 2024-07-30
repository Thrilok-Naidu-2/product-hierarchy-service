package com.marksandspencer.producthierarchy.controller;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.domain.response.ProductHierarchyList;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIds;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

import static io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY;

@RestController
@RequestMapping(value = "/api/producthierarchy", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductHierarchyController {

    private final ProductHierarchyService productHierarchyService;

    private static final String NODES_SCHEMA_JSON_PATH = "/contract/raml/requests/request-details-nodeIds.schema.json";

    private static final String NODES_SCHEMA_JSON_URL  = ProductHierarchyController.class.getResource(NODES_SCHEMA_JSON_PATH).toString();

    @Autowired
    public ProductHierarchyController(final ProductHierarchyService productHierarchyService) {
        this.productHierarchyService = productHierarchyService;
    }

    @Operation(summary = "This will return the details of hierarchy of products with Node Level,Node Value and Parent Node Level")
    @RequestMapping(value = "/v1/nodes/levels/{nodeLevel}/{nodeValue}/parents/levels/{parentNodeLevel}", method = RequestMethod.GET)
    public ResponseEntity<NodeWithParent> getParentAtLevelForNode(
            @PathVariable(required = false) final String nodeValue,
            @PathVariable final String nodeLevel,
            @PathVariable final String parentNodeLevel) {

        validateLevel(nodeLevel);
        validateParentLevel(nodeLevel,  parentNodeLevel);
        final NodeWithParent nodeWithParent = productHierarchyService.getNodeWithParentAtLevel(nodeValue, nodeLevel, parentNodeLevel);

        return new ResponseEntity(nodeWithParent, HttpStatus.OK);
    }

    @Operation(summary = "This will return the details of all the hierarchy present with that Node Level and Parent Node Level ")
    @RequestMapping(value = "/v1/nodes/levels/{nodeLevel}/parents/levels/{parentNodeLevel}", method = RequestMethod.POST, consumes = {"application/json"}, produces = {"application/json"})
    public ResponseEntity<List<NodeWithParent>> getParentsAtLevelForNodeIds(@Valid @RequestBody final NodeIds nodeIds, @PathVariable final String nodeLevel, @PathVariable final String parentNodeLevel) {

        validateInputJson(nodeIds);
        validateLevel(nodeLevel);
        validateParentLevel(nodeLevel, parentNodeLevel);
        validateNodeIds(nodeIds);

        final List<NodeWithParent> nodesWithParents = productHierarchyService.getNodesWithParentAtLevel(nodeIds.getNodeIds(), nodeLevel, parentNodeLevel);

        return new ResponseEntity<>(nodesWithParents, HttpStatus.OK);
    }

    @Parameters({
            @Parameter(name = "page", schema = @Schema(implementation = Integer.class), in = QUERY,
                    description = "Results page you want to retrieve (0..N)"),
            @Parameter(name = "size", schema = @Schema(implementation = Integer.class), in = QUERY,
                    description = "Number of records per page."),
            })

    @Operation(summary = "This will return the details of hierarchy of products with Node Level,Node Value and Children Node Level")
    @RequestMapping(value = "/v1/nodes/levels/{nodeLevel}/{nodeValue}/children/levels/{childNodeLevel}", method = RequestMethod.GET)
    public ResponseEntity<NodeWithChildren> getChildrenAtLevelForNode(
            final Pageable pageable,
            @PathVariable final String nodeValue,
            @PathVariable final String nodeLevel,
            @PathVariable final String childNodeLevel) {

        validateLevel(nodeLevel);
        validateChildLevel(nodeLevel, childNodeLevel);

        final NodeWithChildren nodeWithChildren = productHierarchyService.getNodeWithChildrenAtLevel(nodeValue, nodeLevel, childNodeLevel, pageable);

        return new ResponseEntity(nodeWithChildren, HttpStatus.OK);
    }

    /**
     * Get Product Hierarchy Listing.
     *
     *  @return {@link ProductHierarchyNode}
     */

    @Operation(summary = "This will return a list of all the hierarchy with some key attributes and the hypermedia for paging.")
    @RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
    @Parameters({
            @Parameter(name = "page", schema = @Schema(implementation = Integer.class), in = QUERY,
                    description  = "Results page you want to retrieve (0..N)"),
            @Parameter(name = "size", schema = @Schema(implementation = Integer.class), in = QUERY,
                    description  = "Number of records per page."),
            @Parameter(name = "sort", schema = @Schema(implementation = String.class), in = QUERY,
                    description  = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<ProductHierarchyList> getProductHierarchyListing(final Pageable pageable) {
        return new ResponseEntity<>(new ProductHierarchyList((PageImpl<ProductHierarchyNode>) productHierarchyService.getProductHierarchyListing(pageable)), HttpStatus.OK);
    }

    private void validateLevel(final String level) {
        if (!HierarchyLevel.isValid(level)) {
            throw new ValidationException("Level '" + level + "' is not a valid value");
        }
    }

    private void validateParentLevel(final String nodeLevel, final String parentNodeLevel) {
        validateLevel(parentNodeLevel);

        if (HierarchyLevel.fromCode(nodeLevel).ordinal() <= HierarchyLevel.fromCode(parentNodeLevel).ordinal()) {
            throw parentChildLevelException(parentNodeLevel, nodeLevel);
        }
    }

    private void validateNodeIds(NodeIds nodeIds) {
        if (nodeIds.getNodeIds() == null || nodeIds.getNodeIds().isEmpty()) {
            throw new ValidationException("No Child Level Nodes are present in the request");
        }
    }


    private void validateChildLevel(final String nodeLevel, final String childNodeLevel) {
        validateLevel(childNodeLevel);

        if (HierarchyLevel.fromCode(nodeLevel).ordinal() >= HierarchyLevel.fromCode(childNodeLevel).ordinal()) {
            throw parentChildLevelException(nodeLevel, childNodeLevel);
        }
    }

    private ValidationException parentChildLevelException(final String parentNodeLevel, final String childNodeLevel) {
        return new ValidationException("Parent level '" + parentNodeLevel + "' needs to be smaller than child level '" + childNodeLevel + "'");
    }

    private void validateInputJson(final NodeIds nodeIds) {
        try {

            final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(nodeIds, NODES_SCHEMA_JSON_URL);
            if (!report.isSuccess()) {
                throw new ValidationException(report.toString());
            }

        } catch (IOException | ProcessingException e) {
            throw new ValidationException("Unable to load json schema", e);
        }
    }

}
