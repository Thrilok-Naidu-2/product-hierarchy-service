package com.marksandspencer.producthierarchy.domain.event;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.util.List;

@JsonPropertyOrder(value =
        {"eventId",
                "eventType",
                "eventUrl",
                "eventTime",
                "eventMessage"})
public class NodeTaxCodeUpdateEvent {

    private String eventId;

    private EventType eventType;

    private String eventUrl;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant eventTime;

    private List<NodeIdTaxCode> eventMessage;

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public String getEventUrl() {
        return eventUrl;
    }

    public void setEventUrl(String eventUrl) {
        this.eventUrl = eventUrl;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public List<NodeIdTaxCode> getEventMessage() {
        return eventMessage;
    }

    public void setEventMessage(List<NodeIdTaxCode> eventMessage) {
        this.eventMessage = eventMessage;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        NodeTaxCodeUpdateEvent that = (NodeTaxCodeUpdateEvent) o;

        return new EqualsBuilder()
                .append(eventId, that.eventId)
                .append(eventType, that.eventType)
                .append(eventUrl, that.eventUrl)
                .append(eventTime, that.eventTime)
                .append(eventMessage, that.eventMessage)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(eventId)
                .append(eventType)
                .append(eventUrl)
                .append(eventTime)
                .append(eventMessage)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("eventId", eventId)
                .append("eventType", eventType)
                .append("eventUrl", eventUrl)
                .append("eventTime", eventTime)
                .append("eventMessage", eventMessage)
                .toString();
    }
}
