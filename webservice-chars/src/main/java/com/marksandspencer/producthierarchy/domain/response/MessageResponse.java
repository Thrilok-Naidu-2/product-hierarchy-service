package com.marksandspencer.producthierarchy.domain.response;

public class MessageResponse {
    private String message;

    public MessageResponse() {
    }

    public MessageResponse(final String message) {
        setMessage(message);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "MessageResponse{"
                + "message='" + message + '\''
                + '}';
    }
}
