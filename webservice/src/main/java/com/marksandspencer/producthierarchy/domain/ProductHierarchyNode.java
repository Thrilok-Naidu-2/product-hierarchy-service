package com.marksandspencer.producthierarchy.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "value",
        "level",
        "description",
        "descriptions",
        "parents"})
@Document(collection = "ProductHierarchy")
public class ProductHierarchyNode implements NodeInfo {

    @Id
    @JsonProperty
    @Schema(description = "Unique ID of the node within the hierarchy. Mapped from I0160 ArtHierNode/HierNode. Initial version uses value - future version nodeId")
    private String value;

    @JsonProperty
    @Schema(description = "Level of the node in the hierarchy. Mapped from I0160 ArtHierNode/HierLevel")
    private String level;

    @JsonProperty
    @Schema(description = "Textual definition (Name) of the node. Mapped from I0160 ArtHierNode/ArtHierNodeText/LongText and language key as EN. To be replaced in V2 by the descriptions array")
    private String description;

    @JsonProperty
    @Schema(description = "only available in v2")
    private List<LanguageDescription> descriptions;

    @JsonProperty
    @Schema(description = "in v2 this will be parent as only a single object can exist")
    private List<NodeData> parents;

    public ProductHierarchyNode() {
    }

    public ProductHierarchyNode(final String value, final String level, final String description, final List<LanguageDescription> descriptions, final List<NodeData> parents) {
        this.value = value;
        this.level = level;
        this.description = description;
        this.descriptions = descriptions;
        this.parents = parents;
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

    public List<NodeData> getParents() {
        return parents;
    }

    public void setParents(final List<NodeData> parents) {
        this.parents = parents;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductHierarchyNode node = (ProductHierarchyNode) o;

        return new EqualsBuilder()
                .append(value, node.value)
                .append(level, node.level)
                .append(description, node.description)
                .append(descriptions, node.descriptions)
                .append(parents, node.parents)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(value)
                .append(level)
                .append(description)
                .append(descriptions)
                .append(parents)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductHierarchyNode{"
                + "value='" + value + '\''
                + ", level='" + level + '\''
                + ", description='" + description + '\''
                + ", descriptions='" + descriptions + '\''
                + ", parents=" + parents
                + '}';
    }
}
