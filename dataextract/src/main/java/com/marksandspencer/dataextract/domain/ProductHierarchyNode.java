package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "value",
        "level",
        "description",
        "descriptions",
        "parents"})
@Document(collection = "ProductHierarchy")
public class ProductHierarchyNode implements NodeInfo {

    @Id
    @JsonProperty
    private String value;

    @JsonProperty
    private String level;

    @JsonProperty
    private String description;

    @JsonProperty
    private List<LanguageDescription> descriptions;

    private boolean leafNode;

    @JsonProperty
    private List<NodeData> parents;

    public ProductHierarchyNode() {
    }

    public ProductHierarchyNode(final String value, final String level, final String description, final List<LanguageDescription> descriptions, final List<NodeData> parents, final boolean isLeafNode) {
        this.value = value;
        this.level = level;
        this.description = description;
        this.descriptions = descriptions;
        this.parents = parents;
        this.leafNode = isLeafNode;
    }

    @Override
    public String getValue() {
        return value;
    }

    public void setValue(final String value) {
        this.value = value;
    }

    @Override
    public String getLevel() {
        return level;
    }

    public void setLevel(final String level) {
        this.level = level;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    @Override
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

        final ProductHierarchyNode node = (ProductHierarchyNode) o;

        return new EqualsBuilder()
                .append(value, node.value)
                .append(level, node.level)
                .append(description, node.description)
                .append(descriptions, node.descriptions)
                .append(leafNode, node.leafNode)
                .append(parents, node.parents)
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
                .append(parents)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductHierarchyNode{"
                + "value='" + value + '\''
                + ", level='" + level + '\''
                + ", description='" + description + '\''
                + ", descriptions='" + descriptions + '\''
                + ", leafNode='" + leafNode + '\''
                + ", parents=" + parents
                + '}';
    }
}
