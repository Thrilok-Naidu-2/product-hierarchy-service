package com.marksandspencer.producthierarchy.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.NodeInfo;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "nodeValue",
        "nodeLevel",
        "nodeDescription",
        "parent"})
public class NodeWithParent {

    @JsonProperty
    private String nodeValue;

    @JsonProperty
    private String nodeLevel;

    @JsonProperty
    private String nodeDescription;

    @JsonProperty
    private NodeData parent;

    public NodeWithParent() {
    }

    public NodeWithParent(final NodeInfo nodeInfo, final NodeData parent) {
        this.nodeValue = nodeInfo.getNodeValue();
        this.nodeLevel = nodeInfo.getNodeLevel();
        this.nodeDescription = nodeInfo.getNodeDescription();
        this.parent = parent;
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

    public NodeData getParent() {
        return parent;
    }

    public void setParent(final NodeData parent) {
        this.parent = parent;
    }

    @Override
    public String toString() {
        return "NodeWithParent{"
                + "nodeValue='" + nodeValue + '\''
                + ", nodeLevel='" + nodeLevel + '\''
                + ", nodeDescription='" + nodeDescription + '\''
                + ", parent=" + parent
                + '}';
    }
}
