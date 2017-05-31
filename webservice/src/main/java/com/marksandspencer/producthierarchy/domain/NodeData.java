package com.marksandspencer.producthierarchy.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "nodeValue",
        "nodeLevel",
        "nodeDescription"})
public class NodeData implements NodeInfo {

    @JsonProperty
    private String nodeValue;

    @JsonProperty
    private String nodeLevel;

    @JsonProperty
    private String nodeDescription;

    public NodeData() {
    }

    public NodeData(final NodeInfo nodeInfo) {
        this.nodeValue = nodeInfo.getNodeValue();
        this.nodeLevel = nodeInfo.getNodeLevel();
        this.nodeDescription = nodeInfo.getNodeDescription();
    }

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

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final NodeData nodeData = (NodeData) o;

        return new EqualsBuilder()
                .append(nodeValue, nodeData.nodeValue)
                .append(nodeLevel, nodeData.nodeLevel)
                .append(nodeDescription, nodeData.nodeDescription)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeValue)
                .append(nodeLevel)
                .append(nodeDescription)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "NodeData{"
                + "nodeValue='" + nodeValue + '\''
                + ", nodeLevel='" + nodeLevel + '\''
                + ", nodeDescription='" + nodeDescription + '\''
                + '}';
    }


}
