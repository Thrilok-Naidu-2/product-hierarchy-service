package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/producthierarchy/v1")
public class HierarchyTreeViewExtractController extends AbstractExtractController {

    @Autowired
    public HierarchyTreeViewExtractController(
            @Qualifier("productHierarchyTreeViewDataExtractService") DataExtractService dataExtractService,
            @Qualifier("productHierarchyTreeViewResponseBuilder") ResponseBuilder responseBuilder) {
        super(dataExtractService, responseBuilder);
    }

    @RequestMapping(value = "/dataextract/treeview", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtract()  {
        return super.getDataExtract();
    }

}
