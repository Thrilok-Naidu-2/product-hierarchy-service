package com.marksandspencer.extractor.domain.persistence;

public class LanguageDescription {

	private String description;

	private String language;

	public LanguageDescription(final String description, final String language) {
		this.description = description;
		this.language = language;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(final String description) {
		this.description = description;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(final String language) {
		this.language = language;
	}

	@Override
	public boolean equals(final Object obj) {
		if (obj == null) {
			return false;
		}
		if (!LanguageDescription.class.isAssignableFrom(obj.getClass())) {
			return false;
		}
		final LanguageDescription other = (LanguageDescription) obj;

		if ((this.description == null) ? (other.description != null) :
				!this.description.equals(other.description)) {
			return false;
		}
		if (!this.language.equals(other.language)) {
			return false;
		}
		return true;
	}

	@Override
	public String toString() {
		return "Description: " + description + ", Language: " + language;
	}
}
