package com.marksandspencer.producthierarchy.exception;

public class NoInterfaceTypeFoundException extends RuntimeException {

    private static final long serialVersionID = 1l;

    public NoInterfaceTypeFoundException(final String message) {
        super(message);
    }
}
