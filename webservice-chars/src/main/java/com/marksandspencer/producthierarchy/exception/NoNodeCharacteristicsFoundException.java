package com.marksandspencer.producthierarchy.exception;

public class NoNodeCharacteristicsFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NoNodeCharacteristicsFoundException(final String message) {
        super(message);
    }

}