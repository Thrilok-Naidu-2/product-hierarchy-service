package com.marksandspencer.producthierarchy.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import org.apache.commons.lang3.builder.ToStringBuilder;

import javax.xml.bind.annotation.XmlElement;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "nodeList"
        })
@JsonRootName(value = "nodeList")
public class NodeWithParentList {

    @JsonProperty("nodeList")
    private List<NodeWithParent> nodeWithParents;

    public NodeWithParentList() {
    }

    @XmlElement(name = "nodeList")
    public List<NodeWithParent> getNodeWithParents() {
        return nodeWithParents;
    }

    public void setNodeWithParents(List<NodeWithParent> nodeWithParents) {
        this.nodeWithParents = nodeWithParents;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("nodeWithParents", nodeWithParents)
                .toString();
    }
}
