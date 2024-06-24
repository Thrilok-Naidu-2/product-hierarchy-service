package com.marksandspencer.extractor.domain.mq;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "StandAloneDataExtractStatus")
public class StandAloneDataExtractStatus {

    @Id
    private String id;

    private String extractName;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getExtractName() {
        return extractName;
    }

    public void setExtractName(String extractName) {
        this.extractName = extractName;
    }
}
