package com.marksandspencer.dataextract.domain.reponse;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.dataextract.helper.CustomInstantSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "status",
        "resourceUrl",
        "message",
        "started",
        "expected"})
public class InProgressResponse implements DataExtractResponse {

    @JsonProperty
    private final ResponseStatus status;

    @JsonProperty
    private final String resourceUrl;

    @JsonProperty
    private final String message; //TODO: do we need this?

    @JsonSerialize(using = CustomInstantSerializer.class)
    @JsonProperty
    private final Instant started;

    @JsonSerialize(using = CustomInstantSerializer.class)
    @JsonProperty
    private final Instant expected;

    public InProgressResponse(ResponseStatus status, String resourceUrl, String message, Instant started, Instant expected) {
        this.status = status;
        this.resourceUrl = resourceUrl;
        this.message = message;
        this.started = started;
        this.expected = expected;
    }

    public ResponseStatus getStatus() {
        return status;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public String getMessage() {
        return message;
    }

    public Instant getStarted() {
        return started;
    }

    public Instant getExpected() {
        return expected;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        InProgressResponse that = (InProgressResponse) o;

        return new EqualsBuilder()
                .append(status, that.status)
                .append(resourceUrl, that.resourceUrl)
                .append(message, that.message)
                .append(started, that.started)
                .append(expected, that.expected)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(status)
                .append(resourceUrl)
                .append(message)
                .append(started)
                .append(expected)
                .toHashCode();
    }

}
