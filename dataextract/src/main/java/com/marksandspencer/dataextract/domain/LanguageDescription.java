package com.marksandspencer.dataextract.domain;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class LanguageDescription {

    private String description;

    private String language;

    public LanguageDescription() {
    }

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
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LanguageDescription that = (LanguageDescription) o;

        return new EqualsBuilder()
                .append(description, that.description)
                .append(language, that.language)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(description)
                .append(language)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "LanguageDescription{"
                + "description='" + description + '\''
                + ", language='" + language + '\''
                + '}';
    }
}
