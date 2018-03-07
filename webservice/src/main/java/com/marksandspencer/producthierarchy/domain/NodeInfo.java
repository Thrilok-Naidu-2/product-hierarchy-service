package com.marksandspencer.producthierarchy.domain;

import java.util.List;

public interface NodeInfo {

    String getValue();

    String getLevel();

    String getDescription();

    List<LanguageDescription> getDescriptions();

}
