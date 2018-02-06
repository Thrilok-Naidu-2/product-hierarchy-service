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
        "children"})
@Document(collection = "ProductHierarchy")
public class ProductHierarchyTreeNode implements NodeInfo {

    @Id
    @JsonProperty
    private String value;

    @JsonProperty
    private String level;

    @JsonProperty
    private String description;

    @JsonProperty
    private List<NodeData> children;

    public ProductHierarchyTreeNode() {
    }

    public ProductHierarchyTreeNode(final String value, final String level, final String description, final List<NodeData> children) {
        this.value = value;
        this.level = level;
        this.description = description;
        this.children = children;
    }

    public ProductHierarchyTreeNode(final NodeData parentNodeData, final List<NodeData> children) {
        this.value = parentNodeData.getValue();
        this.level = parentNodeData.getLevel();
        this.description = parentNodeData.getDescription();
        this.children = children;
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

    public List<NodeData> getChildren() {
        return children;
    }

    public void setChildren(final List<NodeData> children) {
        this.children = children;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final ProductHierarchyTreeNode node = (ProductHierarchyTreeNode) o;

        return new EqualsBuilder()
                .append(value, node.value)
                .append(level, node.level)
                .append(description, node.description)
                .append(children, node.children)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(value)
                .append(level)
                .append(description)
                .append(children)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductHierarchyNode{"
                + "value='" + value + '\''
                + ", level='" + level + '\''
                + ", description='" + description + '\''
                + ", children=" + children
                + '}';
    }
}
