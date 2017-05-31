package com.marksandspencer.producthierarchy.controller;


import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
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

    public ProductHierarchyController(final ProductHierarchyService productHierarchyService) {
        this.productHierarchyService = productHierarchyService;
    }

//    @RequestMapping(value = "/v1/nodes/levels/08/{nodeValue}/parents/levels/05", method = RequestMethod.GET)
//    @RequestMapping(value = "/v1/nodes/{nodeValue}/parents/levels/05", method = RequestMethod.GET)
    @RequestMapping(value = "/v1/childNodeLevels/{nodeLevel}/{nodeValue}/parentNodeLevels/{parentNodeLevel}", method = RequestMethod.GET)
    public ResponseEntity<NodeWithParent> getParentAtLevelForNode(
            @PathVariable final String nodeValue,
            @PathVariable final String nodeLevel,
            @PathVariable final String parentNodeLevel) {

        final NodeWithParent nodeWithParent = productHierarchyService.getNodeWithParentAtLevel(nodeValue, nodeLevel, parentNodeLevel);

        return new ResponseEntity(nodeWithParent, HttpStatus.OK);
    }

//    @RequestMapping(value = "/v1/nodes/{nodeValue}/children/levels/08", method = RequestMethod.GET)
    @RequestMapping(value = "/v1/parentNodeLevels/{nodeLevel}/{nodeValue}/childNodeLevels/{childNodeLevel}", method = RequestMethod.GET)
    public ResponseEntity<NodeWithChildren> getChildrenAtLevelForNode(
            @PathVariable final String nodeValue,
            @PathVariable final String nodeLevel,
            @PathVariable final String childNodeLevel) {

        final NodeWithChildren nodeWithChildren = productHierarchyService.getNodeWithChildrenAtLevel(nodeValue, nodeLevel, childNodeLevel);

        return new ResponseEntity(nodeWithChildren, HttpStatus.OK);
    }

    @ExceptionHandler(NoNodeFoundException.class)
    public ResponseEntity<MessageResponse> noProductFoundExceptionHandler(final NoNodeFoundException ex) {
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
    }

}
