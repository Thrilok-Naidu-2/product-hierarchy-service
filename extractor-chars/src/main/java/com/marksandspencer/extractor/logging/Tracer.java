package com.marksandspencer.extractor.logging;

import org.slf4j.Logger;

public class Tracer {

    private final Logger logger;

    public Tracer(Logger logger) {
        this.logger = logger;
    }

    public void start(String message) {
        logger.info("Starting: " + message);
    }

    public void end(String message) {
        logger.info("Finished: " + message);
    }

    public void failed(String message, Exception exception) {
        logger.error("Failed: " + message, exception);
    }

}
