package com.marksandspencer.dataextract.controller;

import org.mockito.InjectMocks;

public class HierarchyExtractControllerTest extends AbstractExtractControllerTest {

    private static final String PRODUCT_HIERARCHY_DATAEXTRACT_PATH = "/api/producthierarchy/v1/dataextract";

    @InjectMocks
    private HierarchyExtractController hierarchyExtractController;


    @Override
    protected AbstractExtractController getController() {
        return hierarchyExtractController;
    }

    @Override
    protected String getPath() {
        return PRODUCT_HIERARCHY_DATAEXTRACT_PATH;
    }
}
