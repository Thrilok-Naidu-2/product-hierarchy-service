package com.marksandspencer.extractor.domain.persistence;

public class NodeData {
	private String value;

	private String level;

	private String description;

	public NodeData(final String value, final String level, final String description) {
		this.level = level;
		this.value = value;
		this.description = description;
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
}
