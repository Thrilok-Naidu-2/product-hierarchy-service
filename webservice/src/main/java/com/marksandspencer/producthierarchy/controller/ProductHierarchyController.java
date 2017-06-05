package com.marksandspencer.producthierarchy.controller;


import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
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
        validateLevel(parentNodeLevel);

        final NodeWithParent nodeWithParent = productHierarchyService.getNodeWithParentAtLevel(nodeValue, nodeLevel, parentNodeLevel);

        return new ResponseEntity(nodeWithParent, HttpStatus.OK);
    }

    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
                    value = "Results page you want to retrieve (0..N)"),
            @ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
                    value = "Number of records per page."),
            @ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
                    value = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    @RequestMapping(value = "/v1/nodes/levels/{nodeLevel}/{nodeValue}/children/levels/{childNodeLevel}", method = RequestMethod.GET)
    public ResponseEntity<NodeWithChildren> getChildrenAtLevelForNode(
            final Pageable pageable,
            @PathVariable final String nodeValue,
            @PathVariable final String nodeLevel,
            @PathVariable final String childNodeLevel) {

        validateLevel(nodeLevel);
        validateLevel(childNodeLevel);

        final NodeWithChildren nodeWithChildren = productHierarchyService.getNodeWithChildrenAtLevel(nodeValue, nodeLevel, childNodeLevel, pageable);

        return new ResponseEntity(nodeWithChildren, HttpStatus.OK);
    }

    private void validateLevel(final String level) {
        if (!HierarchyLevel.isValid(level)) {
            throw new ValidationException("Level '" + level + "' is not a valid value");
        }
    }

    @ExceptionHandler(NoNodeFoundException.class)
    public ResponseEntity<MessageResponse> noProductFoundExceptionHandler(final NoNodeFoundException ex) {
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<MessageResponse> noProductFoundExceptionHandler(final ValidationException ex) {
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<MessageResponse> genericExceptionHandler(final Throwable throwable) {
        return new ResponseEntity<>(new MessageResponse(throwable.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
