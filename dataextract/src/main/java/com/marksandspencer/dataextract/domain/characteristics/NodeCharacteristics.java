package com.marksandspencer.dataextract.domain.characteristics;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "id",
        "attributes"})
@Document(collection = "ProductHierarchyCharacteristics")
public class NodeCharacteristics {

    @Id
    @JsonProperty
    private String id;

    @JsonProperty
    private List<NodeAttribute> attributes;

    public NodeCharacteristics() {
    }

    public NodeCharacteristics(String id, List<NodeAttribute> attributes) {
        this.id = id;
        this.attributes = attributes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<NodeAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<NodeAttribute> attributes) {
        this.attributes = attributes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        NodeCharacteristics that = (NodeCharacteristics) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(attributes, that.attributes)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(attributes)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "NodeCharacteristics{"
                + "id='" + id + '\''
                + ", attributes=" + attributes
                + '}';
    }
}
