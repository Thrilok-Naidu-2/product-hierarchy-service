package com.marksandspencer.dataextract.controller;

import org.mockito.InjectMocks;

public class HierarchyExtractTreeViewControllerTest extends AbstractExtractControllerTest {

	private static final String PRODUCT_HIERARCHY_TREEVIEW_DATAEXTRACT_PATH = "/api/producthierarchy/v1/dataextract/treeview";

	@InjectMocks
	private HierarchyExtractTreeViewController hierarchyExtractTreeViewController;

	@Override
	protected AbstractExtractController getController() {
		return hierarchyExtractTreeViewController;
	}

	@Override
	protected String getPath() {
		return PRODUCT_HIERARCHY_TREEVIEW_DATAEXTRACT_PATH;
	}

}