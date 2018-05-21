package com.marksandspencer.extractor.handler.event;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

public class EventMessageUtils {

    public static Object getEventObjectFromJsonMessage(String eventMessage, Class eventClass) throws IOException {

        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(eventMessage, eventClass);
    }

}
