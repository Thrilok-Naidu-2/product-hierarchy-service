package com.marksandspencer.stack.domain.characteristics;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeAttributePlaceholder {

    private String group;

    private String name;

    private String value;

    public String getGroup() {
        return group;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

}
