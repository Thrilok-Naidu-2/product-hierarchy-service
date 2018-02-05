package com.marksandspencer.producthierarchy.controller;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.main.JsonValidator;
import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIds;
import com.marksandspencer.producthierarchy.domain.wrappers.response.NodeWithParentListWrapper;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;
import java.net.URL;
import java.util.List;

@RestController
@RequestMapping(value = "/api/producthierarchy", produces = {"application/json"})
public class ProductHierarchyController {

    private final ProductHierarchyService productHierarchyService;

    private final String nodesSchemaUrl = "/contract/raml/requests/request-details-nodeIds.schema.json";

    @Autowired
    public ProductHierarchyController(final ProductHierarchyService productHierarchyService) {
        this.productHierarchyService = productHierarchyService;
    }

    @RequestMapping(value = "/v1/nodes/levels/{nodeLevel}/{nodeValue}/parents/levels/{parentNodeLevel}", method = RequestMethod.GET)
    public ResponseEntity<NodeWithParent> getParentAtLevelForNode(
            @PathVariable final String nodeValue,
            @PathVariable final String nodeLevel,
            @PathVariable final String parentNodeLevel) {

        validateLevel(nodeLevel);
        validateParentLevel(nodeLevel, parentNodeLevel);

        final NodeWithParent nodeWithParent = productHierarchyService.getNodeWithParentAtLevel(nodeValue, nodeLevel, parentNodeLevel);

        return new ResponseEntity(nodeWithParent, HttpStatus.OK);
    }

    @RequestMapping(value = "/v1/nodes/details", method = RequestMethod.POST, consumes = {"application/json"}, produces = {"application/json"})
    public ResponseEntity getParentsAtLevelForNodeIds(@Valid @RequestBody final NodeIds nodeIds, @RequestParam(required = true, value = "nodeLevel") final String baseLevel, @RequestParam(required = true, value = "parentLevel") final String parentNodeLevel) {

        final MessageResponse msg = new MessageResponse();

        try {

            final ProcessingReport report = getJsonValidationReport(nodeIds, NodeIds.class.getResource(this.nodesSchemaUrl));
            if (report.isSuccess()) {
                validateLevel(baseLevel);
                validateParentLevel(baseLevel, parentNodeLevel);
                validateNodeIds(nodeIds);

                final List<NodeWithParent> nodeWithParents = productHierarchyService.getNodesWithParentAtLevel(nodeIds.getNodeId(), baseLevel, parentNodeLevel);

                return new ResponseEntity<>(new NodeWithParentListWrapper(nodeWithParents), HttpStatus.OK);
            } else {
                msg.setMessage(report.toString());
                return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
            }

        } catch (IOException e) {
            msg.setMessage("Unable to load json schema");
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }

    }

    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page.")})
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
        if (nodeIds.getNodeId() == null || nodeIds.getNodeId().isEmpty()) {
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

    private ProcessingReport getJsonValidationReport(final Object location, final URL schemaUrl) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        final JsonNode schema = JsonLoader.fromURL(schemaUrl);
        final JsonNode node = mapper.valueToTree(location);
        final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
        return validator.validateUnchecked(schema, node, true);
    }
}
