package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.LanguageDescription;
import com.marksandspencer.extractor.domain.NodeData;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductHierarchyNode {

    @JsonProperty("_id")
    private String id;

    @JsonProperty
    private String level;

    @JsonProperty
    private String description;

    @JsonProperty
    private List<LanguageDescription> descriptions;

    @JsonProperty
    private List<NodeData> parents;

    @JsonProperty
    private String sourceTransactionId;

    public ProductHierarchyNode() {
    }

    public ProductHierarchyNode(final String value, final String level, final String description, final List<LanguageDescription> descriptions, final List<NodeData> parents, final boolean isLeafNode, final String sourceTransactionId) {
        this.id = value;
        this.level = level;
        this.description = description;
        this.descriptions = descriptions;
        this.parents = parents;
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductHierarchyNode node = (ProductHierarchyNode) o;

        return new EqualsBuilder()
                .append(id, node.id)
                .append(level, node.level)
                .append(description, node.description)
                .append(descriptions, node.descriptions)
                .append(parents, node.parents)
                .append(sourceTransactionId, node.sourceTransactionId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(level)
                .append(description)
                .append(descriptions)
                .append(parents)
                .append(sourceTransactionId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductHierarchyNode{"
                + "id='" + id + '\''
                + ", level='" + level + '\''
                + ", description='" + description + '\''
                + ", descriptions='" + descriptions + '\''
                + ", parents=" + parents
                + ", sourceTransactionId=" + sourceTransactionId
                + '}';
    }
}
