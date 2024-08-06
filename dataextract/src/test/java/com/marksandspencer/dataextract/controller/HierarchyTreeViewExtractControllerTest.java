package com.marksandspencer.dataextract.controller;

import org.mockito.InjectMocks;

public class HierarchyTreeViewExtractControllerTest extends AbstractExtractControllerTest {

    private static final String PRODUCT_HIERARCHY_TREEVIEW_DATAEXTRACT_PATH = "/api/producthierarchy/v1/dataextract/treeview";

    @InjectMocks
    private HierarchyTreeViewExtractController hierarchyTreeViewExtractController;

    @Override
    protected AbstractExtractController getController() {
        return hierarchyTreeViewExtractController;
    }

    @Override
    protected String getPath() {
        return PRODUCT_HIERARCHY_TREEVIEW_DATAEXTRACT_PATH;
    }

}