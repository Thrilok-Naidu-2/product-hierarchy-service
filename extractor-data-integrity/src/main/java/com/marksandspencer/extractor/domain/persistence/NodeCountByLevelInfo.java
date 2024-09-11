package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class NodeCountByLevelInfo {

    @JsonProperty
    private String nodeLevel;

    @JsonProperty
    private long nodeCount;

    public String getNodeLevel() {
        return nodeLevel;
    }

    public void setNodeLevel(final String nodeLevel) {
        this.nodeLevel = nodeLevel;
    }

    public long getNodeCount() {
        return nodeCount;
    }

    public void setNodeCount(final long nodeCount) {
        this.nodeCount = nodeCount;
    }

    public NodeCountByLevelInfo() {
    }

    public NodeCountByLevelInfo(final String nodeLevel, final long nodeCount) {
        this.nodeLevel = nodeLevel;
        this.nodeCount = nodeCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final NodeCountByLevelInfo nodeCountByLevelInfo = (NodeCountByLevelInfo) o;

        return new EqualsBuilder()
                .append(nodeLevel, nodeCountByLevelInfo.nodeLevel)
                .append(nodeCount, nodeCountByLevelInfo.nodeCount)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeLevel)
                .append(nodeCount)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "NodeCountByLevelInfo {"
                + "nodeLevel='" + nodeLevel + '\''
                + ", nodeCount='" + nodeCount + '\''
                + '}';
    }
}
