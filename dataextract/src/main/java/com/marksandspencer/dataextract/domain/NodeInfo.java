package com.marksandspencer.dataextract.domain;

import java.util.List;

public interface NodeInfo {

    String getValue();

    String getLevel();

    String getDescription();

    List<LanguageDescription> getDescriptions();

}
