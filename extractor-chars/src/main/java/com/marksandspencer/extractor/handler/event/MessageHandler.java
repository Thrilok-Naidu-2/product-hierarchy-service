package com.marksandspencer.extractor.handler.event;

import java.io.IOException;

public interface MessageHandler {

    public void processMessage(final String eventMessage) throws IOException;
}
