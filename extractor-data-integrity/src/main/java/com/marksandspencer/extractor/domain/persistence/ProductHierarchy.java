package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
@Document(collection = "#{@applicationConfig.getProductHierarchyCollectionName()}")
public class ProductHierarchy {

    /**
     * Please note the attributes below are currently not comprehensive of
     * the entire producthierarchy object.
     */
    @JsonProperty
    private String messageId;

    @JsonProperty
    private String sourceTransactionId;

    @JsonProperty
    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String nodeId;

    @JsonProperty
    private String level;

    public ProductHierarchy(final String nodeId, final String level, final String sourceTransactionId) {
        this.nodeId = nodeId;
        this.level = level;
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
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

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(final String nodeId) {
        this.nodeId = nodeId;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(final String level) {
        this.level = level;
    }

    @Override
    public String toString() {
        return "ProductHierarchy {"
                + "messageId='" + messageId + '\''
                + ", sourceTransactionId='" + sourceTransactionId + '\''
                + ", lastUpdated=" + lastUpdated
                + ", lastUpdatedSource='" + lastUpdatedSource + '\''
                + ", nodeId='" + nodeId + '\''
                + ", level='" + level + '\''
                + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ProductHierarchy productHierarchy = (ProductHierarchy) o;

        return new EqualsBuilder()
                .append(messageId, productHierarchy.messageId)
                .append(sourceTransactionId, productHierarchy.sourceTransactionId)
                .append(lastUpdated, productHierarchy.lastUpdated)
                .append(lastUpdatedSource, productHierarchy.lastUpdatedSource)
                .append(sourceTransactionId, productHierarchy.sourceTransactionId)
                .append(nodeId, productHierarchy.nodeId)
                .append(level, productHierarchy.level)
                .isEquals();
    }

    @Override
    public int hashCode() {
        int result = messageId.hashCode();
        result = 31 * result + messageId.hashCode();
        result = 31 * result + sourceTransactionId.hashCode();
        result = 31 * result + lastUpdated.hashCode();
        result = 31 * result + lastUpdatedSource.hashCode();
        result = 31 * result + sourceTransactionId.hashCode();
        result = 31 * result + nodeId.hashCode();
        result = 31 * result + level.hashCode();
        return result;
    }
}
