package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.util.List;

@JsonPropertyOrder(value =
        {"eventId",
                "eventName",
                "eventType",
                "eventUrl",
                "eventTime",
                "eventMessages"})
public class NodeTaxCodeUpdateEvent {

    private String eventId;

    private String eventName;

    private String eventType;

    private String eventUrl;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant eventTime;

    private List<EventMessage> eventMessages;


    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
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

    public List<EventMessage> getEventMessages() {
        return eventMessages;
    }

    public void setEventMessages(List<EventMessage> eventMessages) {
        this.eventMessages = eventMessages;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        NodeTaxCodeUpdateEvent that = (NodeTaxCodeUpdateEvent) o;

        return new EqualsBuilder()
                .append(eventId, that.eventId)
                .append(eventName, that.eventName)
                .append(eventType, that.eventType)
                .append(eventUrl, that.eventUrl)
                .append(eventTime, that.eventTime)
                .append(eventMessages, that.eventMessages)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(eventId)
                .append(eventName)
                .append(eventType)
                .append(eventUrl)
                .append(eventTime)
                .append(eventMessages)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("eventId", eventId)
                .append("eventName", eventName)
                .append("eventType", eventType)
                .append("eventUrl", eventUrl)
                .append("eventTime", eventTime)
                .append("eventMessages", eventMessages)
                .toString();
    }

    public static class EventMessage {

        private String nodeId;

        private String taxCode;

        @JsonSerialize(using = CustomInstantIsoSerializer.class)
        @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
        private Instant timeStamp;

        public EventMessage() {

        }

        public EventMessage(final String nodeId, final String taxCode, final Instant timeStamp) {
            this.nodeId = nodeId;
            this.taxCode = taxCode;
            this.timeStamp = timeStamp;
        }

        public String getNodeId() {
            return nodeId;
        }

        public void setNodeId(String nodeId) {
            this.nodeId = nodeId;
        }

        public String getTaxCode() {
            return taxCode;
        }

        public void setTaxCode(String taxCode) {
            this.taxCode = taxCode;
        }

        public Instant getTimeStamp() {
            return timeStamp;
        }

        public void setTimeStamp(final Instant timeStamp) {
            this.timeStamp = timeStamp;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            EventMessage that = (EventMessage) o;

            return new EqualsBuilder()
                    .append(nodeId, that.nodeId)
                    .append(taxCode, that.taxCode)
                    .append(timeStamp, that.timeStamp)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(nodeId)
                    .append(taxCode)
                    .append(timeStamp)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("nodeId", nodeId)
                    .append("taxCode", taxCode)
                    .append("timeStamp", timeStamp)
                    .toString();
        }
    }
}