package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "value",
        "level",
        "description",
        "descriptions",
        "children"})
public class NodeWithChildren implements NodeInfo {

    @Id
    @JsonProperty
    private String value;

    @JsonProperty
    private String level;

    @JsonProperty
    private String description;

	@JsonProperty
	private List<LanguageDescription> descriptions;

    @JsonProperty
    private List<NodeData> children;

    public NodeWithChildren() {
    }

    public NodeWithChildren(final String value, final String level, final String description, final List<NodeData> children) {
        this.value = value;
        this.level = level;
        this.description = description;
        this.children = children;
    }

    public NodeWithChildren(final String value, final String level, final String description, final List<LanguageDescription> descriptions, final List<NodeData> children) {
        this.value = value;
        this.level = level;
        this.description = description;
        this.descriptions = descriptions;
        this.children = children;
    }

    public NodeWithChildren(final NodeInfo parentNodeData, final List<NodeData> children) {
        this(
                parentNodeData.getValue(),
                parentNodeData.getLevel(),
                parentNodeData.getDescription(),
                parentNodeData.getDescriptions(),
                children
        );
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

	@Override
	public List<LanguageDescription> getDescriptions() {
		return descriptions;
	}

	public void setDescriptions(final List<LanguageDescription> descriptions) {
		this.descriptions = descriptions;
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

        final NodeWithChildren node = (NodeWithChildren) o;

        return new EqualsBuilder()
                .append(value, node.value)
                .append(level, node.level)
                .append(description, node.description)
				.append(descriptions, node.descriptions)
                .append(children, node.children)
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
        return new ToStringBuilder(this)
                .append("value", value)
                .append("level", level)
                .append("description", description)
				.append("descriptions", descriptions)
                .append("children", children)
                .toString();
    }
}
