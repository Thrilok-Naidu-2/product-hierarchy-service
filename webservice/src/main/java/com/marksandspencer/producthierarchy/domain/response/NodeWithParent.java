package com.marksandspencer.producthierarchy.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.NodeInfo;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "value",
        "level",
        "description",
        "parent"})
public class NodeWithParent {

    @JsonProperty
    private String value;

    @JsonProperty
    private String level;

    @JsonProperty
    private String description;

    @JsonProperty
    private NodeData parent;

    public NodeWithParent() {
    }

    public NodeWithParent(final NodeInfo nodeInfo, final NodeData parent) {
        this.value = nodeInfo.getValue();
        this.level = nodeInfo.getLevel();
        this.description = nodeInfo.getDescription();
        this.parent = parent;
    }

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

    public NodeData getParent() {
        return parent;
    }

    public void setParent(final NodeData parent) {
        this.parent = parent;
    }

    @Override
    public String toString() {
        return "NodeWithParent{"
                + "value='" + value + '\''
                + ", level='" + level + '\''
                + ", description='" + description + '\''
                + ", parent=" + parent
                + '}';
    }
}
