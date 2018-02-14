package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "value",
        "level",
        "description",
        "children"})
public class NodeWithChildReferences extends NodeData {

    @JsonProperty
    private List<NodeWithChildReferences> children;

    public NodeWithChildReferences() {
    }

    public NodeWithChildReferences(final String value, final String level, final String description, final List<NodeWithChildReferences> children) {
        super(value, level, description);
        this.children = children;
    }

    public NodeWithChildReferences(final NodeInfo parentNodeData, final List<NodeWithChildReferences> children) {
        this(
                parentNodeData.getValue(),
                parentNodeData.getLevel(),
                parentNodeData.getDescription(),
                children
        );
    }

    public List<NodeWithChildReferences> getChildren() {
        return children;
    }

    public void setChildren(final List<NodeWithChildReferences> children) {
        this.children = children;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final NodeWithChildReferences that = (NodeWithChildReferences) o;

        return new EqualsBuilder()
                .appendSuper(super.equals(o))
                .append(children, that.children)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .appendSuper(super.hashCode())
                .append(children)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("children", children)
                .toString();
    }
}
