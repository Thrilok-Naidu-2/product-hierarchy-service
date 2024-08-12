package com.marksandspencer.extractor.domain;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class AttributeValues {

    private String group;

    private String name;

    private String value;

    public AttributeValues() {
    }

    public AttributeValues(final String group, final String name, final String value) {
        this.group = group;
        this.name = name;
        this.value = value;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final AttributeValues that = (AttributeValues) o;

        return new EqualsBuilder()
                .append(group, that.group)
                .append(name, that.name)
                .append(value, that.value)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(group)
                .append(name)
                .append(value)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "LanguageDescription{"
                + "group='" + group + '\''
                + ", name='" + name + '\''
                + ", value='" + value + '\''
                + '}';
    }
}
