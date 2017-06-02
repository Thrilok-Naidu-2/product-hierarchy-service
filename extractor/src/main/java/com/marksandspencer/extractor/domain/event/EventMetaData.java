package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.HashMap;
import java.util.Map;

@JsonPropertyOrder(value =
                {"childHierNode",
                "changedAttributes",
                "eventMessage"})
@JsonClassDescription(value = "eventMetaData")
public class EventMetaData {
    @JsonProperty
    private String childHierNode;

    @JsonProperty
    private String eventMessage;

    @JsonProperty
    private Map changedAttributes = new HashMap();


    public String getEventMessage() {
        return eventMessage;
    }

    public void setEventMessage(final String eventMessage) {
        this.eventMessage = eventMessage;
    }

    public Map getChangedAttributes() {
        return changedAttributes;
    }

    public void setChangedAttributes(final Map changedAttributes) {
        this.changedAttributes = changedAttributes;
    }

    public String getChildHierNode() {
        return childHierNode;
    }

    public void setChildHierNode(final String childHierNode) {
        this.childHierNode = childHierNode;
    }
}

