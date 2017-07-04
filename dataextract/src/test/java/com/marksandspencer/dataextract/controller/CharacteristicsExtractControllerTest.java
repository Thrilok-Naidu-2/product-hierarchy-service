package com.marksandspencer.dataextract.controller;

import org.mockito.InjectMocks;

public class CharacteristicsExtractControllerTest extends AbstractExtractControllerTest {

    private static final String CHARACTERISTICS_DATAEXTRACT_PATH = "/api/producthierarchy/v1/characteristics/dataextract";

    @InjectMocks
    private CharacteristicsExtractController controller;

    @Override
    protected AbstractExtractController getController() {
        return controller;
    }

    @Override
    protected String getPath() {
        return CHARACTERISTICS_DATAEXTRACT_PATH;
    }
}
