package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "ProductHierarchyCharacteristicsDelete")
public class ProductHierDelete {

    private List<String> nodeIDList;

    @LastModifiedDate
    private Instant lastUpdated;

    private Instant lastUpdatedSource;

    @Id
    @JsonProperty
    private String sourceTransactionId;


    public List<String> getNodeID() {
        return nodeIDList;
    }

    public void setNodeID(List<String> nodeID) {
        this.nodeIDList = nodeID;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }


    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }




    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("nodeIDList", nodeIDList)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("sourceTransactionId", sourceTransactionId)
                .toString();
    }
}
