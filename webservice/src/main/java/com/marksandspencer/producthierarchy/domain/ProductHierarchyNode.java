package com.marksandspencer.producthierarchy.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "nodeValue",
        "nodeLevel",
        "nodeDescription",
        "parent"})
@Document(collection = "ProductHierarchy")
public class ProductHierarchyNode implements NodeInfo {

    @Id
    @JsonProperty
    private String nodeValue;

    @JsonProperty
    private String nodeLevel;

    @JsonProperty
    private String nodeDescription;

    @JsonProperty
    private NodeData parent;

    @Override
    public String getNodeValue() {
        return nodeValue;
    }

    public void setNodeValue(final String nodeValue) {
        this.nodeValue = nodeValue;
    }

    @Override
    public String getNodeLevel() {
        return nodeLevel;
    }

    public void setNodeLevel(final String nodeLevel) {
        this.nodeLevel = nodeLevel;
    }

    @Override
    public String getNodeDescription() {
        return nodeDescription;
    }

    public void setNodeDescription(final String nodeDescription) {
        this.nodeDescription = nodeDescription;
    }

    public NodeData getParent() {
        return parent;
    }

    public void setParent(final NodeData parent) {
        this.parent = parent;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final ProductHierarchyNode node = (ProductHierarchyNode) o;

        return new EqualsBuilder()
                .append(nodeValue, node.nodeValue)
                .append(nodeLevel, node.nodeLevel)
                .append(nodeDescription, node.nodeDescription)
                .append(parent, node.parent)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeValue)
                .append(nodeLevel)
                .append(nodeDescription)
                .append(parent)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductHierarchyNode{"
                + "nodeValue='" + nodeValue + '\''
                + ", nodeLevel='" + nodeLevel + '\''
                + ", nodeDescription='" + nodeDescription + '\''
                + ", parent=" + parent
                + '}';
    }
}
