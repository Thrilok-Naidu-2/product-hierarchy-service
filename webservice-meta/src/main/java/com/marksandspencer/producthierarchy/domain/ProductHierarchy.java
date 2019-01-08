package com.marksandspencer.producthierarchy.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.time.LocalDate;

/**
 * This class holds the full details of the productHierarchy objects.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class ProductHierarchy {

	/**
	 * Please note the attributes below are currently not comprehensive of
	 * the entire productHierarchy object.
	 */

	@JsonProperty
	private String messageId;

	@JsonProperty
	private String sourceTransactionId;

	@JsonProperty
	private String offset;

	@JsonProperty
	@LastModifiedDate
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant lastUpdated;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	private LocalDate createdOn;

	@JsonProperty
	@Id
	@Field(value = "_id")
	private String nodeId;

	@JsonProperty
	private String parentProductId;

	@JsonProperty
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	private Instant lastUpdatedSource;

	@JsonProperty
	private String status;

	@JsonProperty
	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate suspendedDate;


	public String getMessageId() {
		return messageId;
	}

	public void setMessageId(final String messageId) {
		this.messageId = messageId;
	}

	public String getSourceTransactionId() {
		return sourceTransactionId;
	}

	public void setSourceTransactionId(final String sourceTransactionId) {
		this.sourceTransactionId = sourceTransactionId;
	}

	public String getOffset() {
		return offset;
	}

	public void setOffset(final String offset) {
		this.offset = offset;
	}

	public Instant getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(final Instant lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	public LocalDate getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(final LocalDate createdOn) {
		this.createdOn = createdOn;
	}

	public String getNodeId() {
		return nodeId;
	}

	public void setNodeId(final String nodeId) {
		this.nodeId = nodeId;
	}

	public String getParentProductId() {
		return parentProductId;
	}

	public void setParentProductId(final String parentProductId) {
		this.parentProductId = parentProductId;
	}

	public Instant getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(final Instant lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(final String status) {
		this.status = status;
	}

	public LocalDate getSuspendedDate() {
		return suspendedDate;
	}

	public void setSuspendedDate(final LocalDate suspendedDate) {
		this.suspendedDate = suspendedDate;
	}

	@Override
	public String toString() {
		return "ProductHierarchy{"
				+ "messageId='" + messageId + '\''
				+ ", sourceTransactionId='" + sourceTransactionId + '\''
				+ ", offset='" + offset + '\''
				+ ", lastUpdated=" + lastUpdated
				+ ", createdOn=" + createdOn
				+ ", nodeId='" + nodeId + '\''
				+ ", parentProductId='" + parentProductId + '\''
				+ ", lastUpdatedSource=" + lastUpdatedSource
				+ ", status='" + status + '\''
				+ ", suspendedDate=" + suspendedDate + '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ProductHierarchy producthierarchy = (ProductHierarchy) o;

		if (!messageId.equals(producthierarchy.messageId)) {
			return false;
		}
		if (!sourceTransactionId.equals(producthierarchy.sourceTransactionId)) {
			return false;
		}
		if (!offset.equals(producthierarchy.offset)) {
			return false;
		}
		if (!lastUpdated.equals(producthierarchy.lastUpdated)) {
			return false;
		}
		if (!createdOn.equals(producthierarchy.createdOn)) {
			return false;
		}
		if (!nodeId.equals(producthierarchy.nodeId)) {
			return false;
		}
		if (!parentProductId.equals(producthierarchy.parentProductId)) {
			return false;
		}
		if (!lastUpdatedSource.equals(producthierarchy.lastUpdatedSource)) {
			return false;
		}
		if (!status.equals(producthierarchy.status)) {
			return false;
		}
		return suspendedDate != null ? suspendedDate.equals(producthierarchy.suspendedDate) : producthierarchy.suspendedDate == null;
	}

	@Override
	public int hashCode() {
		int result = messageId.hashCode();
		result = 31 * result + sourceTransactionId.hashCode();
		result = 31 * result + offset.hashCode();
		result = 31 * result + lastUpdated.hashCode();
		result = 31 * result + createdOn.hashCode();
		result = 31 * result + nodeId.hashCode();
		result = 31 * result + parentProductId.hashCode();
		result = 31 * result + lastUpdatedSource.hashCode();
		result = 31 * result + status.hashCode();
		result = 31 * result + (suspendedDate != null ? suspendedDate.hashCode() : 0);
		return result;
	}


}
