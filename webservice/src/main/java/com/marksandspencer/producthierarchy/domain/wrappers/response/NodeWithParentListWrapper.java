package com.marksandspencer.producthierarchy.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import org.apache.commons.lang3.builder.ToStringBuilder;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

/**
 * This class is used to create a list of Location objects.
 * Wrappers are used to be able to return XML responses as well as JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "nodeList"
        })
@JsonRootName(value = "nodeList")
@XmlType(propOrder = {
        "nodeList"
        })
// the below two lines put a wrapper around the json
//@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
//@JsonTypeName("locations")
@XmlRootElement(name = "nodeList")
public class NodeWithParentListWrapper {

    @JsonProperty("nodeList")
    private List<NodeWithParent> nodeWithParents;

    public NodeWithParentListWrapper() {
    }

    public NodeWithParentListWrapper(final List<NodeWithParent> nodeWithParents) {
        this.nodeWithParents = nodeWithParents;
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
