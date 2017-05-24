package com.marksandspencer.extractor.domain.persistence;

/**
 * Created by b8280463 on 23/05/2017.
 */
public class Node {
	private String nodeValue;
	private String nodeLevel;
	private String nodeDescription;

	public String getNodeValue() {
		return nodeValue;
	}

	public void setNodeValue(String nodeValue) {
		this.nodeValue = nodeValue;
	}

	public String getNodeLevel() {
		return nodeLevel;
	}

	public void setNodeLevel(String nodeLevel) {
		this.nodeLevel = nodeLevel;
	}

	public String getNodeDescription() {
		return nodeDescription;
	}

	public void setNodeDescription(String nodeDescription) {
		this.nodeDescription = nodeDescription;
	}
}
