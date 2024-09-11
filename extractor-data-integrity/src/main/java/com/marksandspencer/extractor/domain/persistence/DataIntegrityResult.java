package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "product-hierarchy-data-integrity-admin")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class DataIntegrityResult {

    @JsonProperty
    @Id
    private String sourceTransactionId;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant startTime;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant endTime;

    @JsonProperty
    private String iDocInSap;

    @JsonProperty
    private String iDocInMongo;

    @JsonProperty
    private String offset;

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    @JsonProperty
    private List<NodeCountByLevelInfo> nodeCountByLevelInSap;

    @JsonProperty
    private List<NodeCountByLevelInfo> nodeCountByLevelInMongo;

    @JsonProperty
    private List<NodeCountByLevelInfo> additionalNodeCountByLevelInSap;

    @JsonProperty
    private List<NodeCountByLevelInfo> additionalNodeCountByLevelInMongo;

    @JsonProperty
    private List<NodeCountByLevelInfo> missingProductHierarchyEventsCountByLevel;

    @JsonProperty
    private List<String> deletedProductHierarchyEventSent;

    @JsonProperty
    private List<String> missingProductHierarchyCharsEventsByHierNode;

    @JsonProperty
    private List<String> missingProductHierarchyCharsDeleteEventsByHierNode;

    @JsonProperty
    @LastModifiedDate
    @Indexed(name = "lastUpdated_1", background = true)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @Indexed(name = "lastUpdatedSource_1", background = true)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(final Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(final Instant endTime) {
        this.endTime = endTime;
    }

    public List<NodeCountByLevelInfo> getNodeCountByLevelInSap() {
        return nodeCountByLevelInSap;
    }

    public void setNodeCountByLevelInSap(final List<NodeCountByLevelInfo> nodeCountByLevelInSap) {
        this.nodeCountByLevelInSap = nodeCountByLevelInSap;
    }

    public List<NodeCountByLevelInfo> getNodeCountByLevelInMongo() {
        return nodeCountByLevelInMongo;
    }

    public void setNodeCountByLevelInMongo(final List<NodeCountByLevelInfo> nodeCountByLevelInMongo) {
        this.nodeCountByLevelInMongo = nodeCountByLevelInMongo;
    }

    public List<NodeCountByLevelInfo> getAdditionalNodeCountByLevelInSap() {
        return additionalNodeCountByLevelInSap;
    }

    public void setAdditionalNodeCountByLevelInSap(final List<NodeCountByLevelInfo> additionalNodeCountByLevelInSap) {
        this.additionalNodeCountByLevelInSap = additionalNodeCountByLevelInSap;
    }

    public List<NodeCountByLevelInfo> getAdditionalNodeCountByLevelInMongo() {
        return additionalNodeCountByLevelInMongo;
    }

    public void setAdditionalNodeCountByLevelInMongo(final List<NodeCountByLevelInfo> additionalNodeCountByLevelInMongo) {
        this.additionalNodeCountByLevelInMongo = additionalNodeCountByLevelInMongo;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getiDocInSap() {
        return iDocInSap;
    }

    public void setiDocInSap(final String iDocInSap) {
        this.iDocInSap = iDocInSap;
    }

    public String getiDocInMongo() {
        return iDocInMongo;
    }

    public void setiDocInMongo(final String iDocInMongo) {
        this.iDocInMongo = iDocInMongo;
    }

    public List<NodeCountByLevelInfo> getMissingProductHierarchyEventsCountByLevel() {
        return missingProductHierarchyEventsCountByLevel;
    }

    public void setMissingProductHierarchyEventsCountByLevel(List<NodeCountByLevelInfo> missingProductHierarchyEventsCountByLevel) {
        this.missingProductHierarchyEventsCountByLevel = missingProductHierarchyEventsCountByLevel;
    }

    public List<String> getDeletedProductHierarchyEventSent() {
        return deletedProductHierarchyEventSent;
    }

    public void setDeletedProductHierarchyEventSent(List<String> deletedProductHierarchyEventSent) {
        this.deletedProductHierarchyEventSent = deletedProductHierarchyEventSent;
    }

    public List<String> getMissingProductHierarchyCharsEventsByHierNode() {
        return missingProductHierarchyCharsEventsByHierNode;
    }

    public void setMissingProductHierarchyCharsEventsByHierNode(List<String> missingProductHierarchyCharsEventsByHierNode) {
        this.missingProductHierarchyCharsEventsByHierNode = missingProductHierarchyCharsEventsByHierNode;
    }

    public List<String> getMissingProductHierarchyCharsDeleteEventsByHierNode() {
        return missingProductHierarchyCharsDeleteEventsByHierNode;
    }

    public void setMissingProductHierarchyCharsDeleteEventsByHierNode(List<String> missingProductHierarchyCharsDeleteEventsByHierNode) {
        this.missingProductHierarchyCharsDeleteEventsByHierNode = missingProductHierarchyCharsDeleteEventsByHierNode;
    }

    @Override
    public String toString() {
        return "DataIntegrityResult {"
                + ", startTime=" + startTime
                + ", endTime=" + endTime
                + ", iDocInSap=" + iDocInSap
                + ", iDocInMongo=" + iDocInMongo
                + ", sourceTransactionId='" + sourceTransactionId + '\''
                + ", nodeCountByLevelInSap='" + nodeCountByLevelInSap + '\''
                + ", nodeCountByLevelInMongo='" + nodeCountByLevelInMongo + '\''
                + ", additionalNodeCountByLevelInSap='" + additionalNodeCountByLevelInSap + '\''
                + ", additionalNodeCountByLevelInMongo='" + additionalNodeCountByLevelInMongo + '\''
                + ", missingProductHierarchyEventsCountByLevel='" + missingProductHierarchyEventsCountByLevel + '\''
                + ", deletedProductHierarchyEventSent='" + deletedProductHierarchyEventSent + '\''
                + ", missingProductHierarchyCharsEventsByHierNode=" + missingProductHierarchyCharsEventsByHierNode + '\''
                + ", missingProductHierarchyCharsDeleteEventsByHierNode=" + missingProductHierarchyCharsDeleteEventsByHierNode + '\''
                + ", lastUpdated=" + lastUpdated
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';
    }
}
