package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "value",
        "level",
        "description",
        "descriptions",
        "parents"})
@Document(collection = "ProductHierarchy")
public class ProductHierarchy {

    @Id
    @JsonProperty
    private String value;

    @JsonProperty
    @Indexed(name = "level_1", background = true)
    private String level;

    @JsonProperty
    private String description;

    @JsonProperty
    private List<LanguageDescription> descriptions;

    @JsonProperty
    private boolean leafNode;

    @LastModifiedDate
    private Instant lastUpdated;


    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    private String messageId;

    private String sourceTransactionId;

    @JsonProperty
    private List<NodeData> parents;

    public String getValue() {
        return value;
    }

    public void setValue(final String value) {
        this.value = value;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(final String level) {
        this.level = level;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public List<LanguageDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(final List<LanguageDescription> descriptions) {
        this.descriptions = descriptions;
    }

    public List<NodeData> getParents() {
        return parents;
    }

    public void setParents(final List<NodeData> parents) {
        this.parents = parents;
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

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public boolean isLeafNode() {
        return leafNode;
    }

    public void setLeafNode(final boolean leafNode) {
        this.leafNode = leafNode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductHierarchy productHierarchy = (ProductHierarchy) o;

        return new EqualsBuilder()
                .append(value, productHierarchy.value)
                .append(level, productHierarchy.level)
                .append(description, productHierarchy.description)
                .append(descriptions, productHierarchy.descriptions)
                .append(leafNode, productHierarchy.leafNode)
                .append(messageId, productHierarchy.messageId)
                .append(lastUpdatedSource, productHierarchy.lastUpdatedSource)
                .append(sourceTransactionId, productHierarchy.sourceTransactionId)
                .append(parents, productHierarchy.parents)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(value)
                .append(level)
                .append(description)
                .append(descriptions)
                .append(leafNode)
                .append(messageId)
                .append(lastUpdatedSource)
                .append(sourceTransactionId)
                .append(parents)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("value", value)
                .append("level", level)
                .append("description", description)
                .append("descriptions", descriptions)
                .append("leafNode", leafNode)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("messageId", messageId)
                .append("sourceTransactionId", sourceTransactionId)
                .append("parents", parents)
                .toString();
    }
}