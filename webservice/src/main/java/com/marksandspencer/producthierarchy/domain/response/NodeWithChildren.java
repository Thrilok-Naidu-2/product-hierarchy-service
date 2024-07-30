package com.marksandspencer.producthierarchy.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.producthierarchy.domain.LanguageDescription;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.NodeInfo;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.domain.Page;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "value",
        "level",
        "description",
        "children"})
public class NodeWithChildren {

    @JsonProperty
    private String value;

    @JsonProperty
    private String level;

    @JsonProperty
    private String description;

    @JsonProperty
    private List<LanguageDescription> descriptions;

    @JsonProperty
    private Page<NodeData> children;

    public NodeWithChildren() {
    }

    public NodeWithChildren(final NodeInfo nodeInfo, final Page<NodeData> children) {
        this.value = nodeInfo.getValue();
        this.level = nodeInfo.getLevel();
        this.description = nodeInfo.getDescription();
        this.descriptions = nodeInfo.getDescriptions();
        this.children = children;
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

    public List<LanguageDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(final List<LanguageDescription> descriptions) {
        this.descriptions = descriptions;
    }

    public Page<NodeData> getChildren() {
        return children;
    }

    public void setChildren(final Page<NodeData> children) {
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

        final NodeWithChildren that = (NodeWithChildren) o;

        return new EqualsBuilder()
                .append(value, that.value)
                .append(level, that.level)
                .append(description, that.description)
                .append(descriptions, that.descriptions)
                .append(children, that.children)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(value)
                .append(level)
                .append(description)
                .append(descriptions)
                .append(children)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "NodeWithChildren{"
                + "value='" + value + '\''
                + ", level='" + level + '\''
                + ", description='" + description + '\''
                + ", descriptions='" + descriptions + '\''
                + ", children=" + children
                + '}';
    }
}
