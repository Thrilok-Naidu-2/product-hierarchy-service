package com.marksandspencer.producthierarchy.controller;


import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/producthierarchy", produces = {"application/json"})
public class ProductHierarchyController {

    private final ProductHierarchyService productHierarchyService;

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

    private void validateChildLevel(final String nodeLevel, final String childNodeLevel) {
        validateLevel(childNodeLevel);

        if (HierarchyLevel.fromCode(nodeLevel).ordinal() >= HierarchyLevel.fromCode(childNodeLevel).ordinal()) {
            throw parentChildLevelException(nodeLevel, childNodeLevel);
        }
    }

    private ValidationException parentChildLevelException(final String parentNodeLevel, final String childNodeLevel) {
        return new ValidationException("Parent level '" + parentNodeLevel + "' needs to be smaller than child level '" + childNodeLevel + "'");
    }

}
