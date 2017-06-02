package com.marksandspencer.extractor.domain.persistence;

public class NodeData {
	private String nodeValue;

	private String nodeLevel;

	private String nodeDescription;

	public NodeData(final String nodeLevel, final String nodeValue, final String nodeDescription) {
		this.nodeLevel = nodeLevel;
		this.nodeValue = nodeValue;
		this.nodeDescription = nodeDescription;
	}

	public String getNodeValue() {
		return nodeValue;
	}

	public void setNodeValue(final String nodeValue) {
		this.nodeValue = nodeValue;
	}

	public String getNodeLevel() {
		return nodeLevel;
	}

	public void setNodeLevel(final String nodeLevel) {
		this.nodeLevel = nodeLevel;
	}

	public String getNodeDescription() {
		return nodeDescription;
	}

	public void setNodeDescription(final String nodeDescription) {
		this.nodeDescription = nodeDescription;
	}
}
