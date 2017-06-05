package com.marksandspencer.producthierarchy.exception;

public class NoNodeFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoNodeFoundException(final String message) {
        super(message);
    }

}
