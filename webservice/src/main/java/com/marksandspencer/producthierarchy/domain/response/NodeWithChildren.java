package com.marksandspencer.producthierarchy.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.NodeInfo;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "nodeValue",
        "nodeLevel",
        "nodeDescription",
        "children"})
public class NodeWithChildren {

    @JsonProperty
    private String nodeValue;

    @JsonProperty
    private String nodeLevel;

    @JsonProperty
    private String nodeDescription;

    @JsonProperty
    private List<NodeData> children;

    public NodeWithChildren() {
    }

    public NodeWithChildren(final NodeInfo nodeInfo, final List<NodeData> children) {
        this.nodeValue = nodeInfo.getNodeValue();
        this.nodeLevel = nodeInfo.getNodeLevel();
        this.nodeDescription = nodeInfo.getNodeDescription();
        this.children = children;
    }

    public String getNodeValue() {
        return nodeValue;
    }

    public void setNodeValue(final String nodeValue) {
        this.nodeValue = nodeValue;
    }

    public String getNodeLevel() {
        return nodeLevel;
    }

    public void setNodeLevel(final String nodeLevel) {
        this.nodeLevel = nodeLevel;
    }

    public String getNodeDescription() {
        return nodeDescription;
    }

    public void setNodeDescription(final String nodeDescription) {
        this.nodeDescription = nodeDescription;
    }

    public List<NodeData> getChildren() {
        return children;
    }

    public void setChildren(final List<NodeData> children) {
        this.children = children;
    }

    @Override
    public String toString() {
        return "NodeWithChildren{"
                + "nodeValue='" + nodeValue + '\''
                + ", nodeLevel='" + nodeLevel + '\''
                + ", nodeDescription='" + nodeDescription + '\''
                + ", children=" + children
                + '}';
    }
}
