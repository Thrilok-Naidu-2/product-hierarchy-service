package com.marksandspencer.extractor.domain.persistence;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

public class NodeData {
    private String value;

    private String level;

    private String description;

    private List<LanguageDescription> descriptions;

    public NodeData(final String value, final String level, final String description, final List<LanguageDescription> descriptions) {
        this.level = level;
        this.value = value;
        this.description = description;
        this.descriptions = descriptions;
    }

    public String getValue() {
        return value;
    }

    public void setValue(final String nodeValue) {
        this.value = nodeValue;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(final String nodeLevel) {
        this.level = nodeLevel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String nodeDescription) {
        this.description = description;
    }

    public List<LanguageDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(final List<LanguageDescription> descriptions) {
        this.descriptions = descriptions;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final NodeData nodeData = (NodeData) o;

        return new EqualsBuilder()
                .append(value, nodeData.value)
                .append(level, nodeData.level)
                .append(description, nodeData.description)
                .append(descriptions, nodeData.descriptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(value)
                .append(level)
                .append(description)
                .append(descriptions)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Node{"
                + "value='" + value + '\''
                + ", level='" + level + '\''
                + ", description='" + description + '\''
                + ", descriptions='" + descriptions + '\''
                + '}';
    }

}
