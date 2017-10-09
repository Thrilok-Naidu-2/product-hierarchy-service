package com.marksandspencer.stack.domain;

import org.springframework.data.annotation.Id;

public class Placeholder {

    @Id
    protected String value;

    public String getValue() {
        return value;
    }

}
