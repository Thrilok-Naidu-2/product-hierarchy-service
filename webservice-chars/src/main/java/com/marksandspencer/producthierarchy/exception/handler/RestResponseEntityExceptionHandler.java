package com.marksandspencer.producthierarchy.exception.handler;

import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.exception.NoNodeCharacteristicsFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;

import java.time.Instant;
import java.util.HashMap;
import java.util.UUID;

@EnableWebMvc
@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {
    private static final String COLON = "  :  ";

    private static final String CONTENTTYPE = "Content-Type";

    private static final String CONTENTTYPE_VAL = "application/json; charset=UTF-8";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    HttpHeaders headers = new HttpHeaders();

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleException(final Exception ex) {
        String errorRef = logError(ex);
        headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
        return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NoNodeCharacteristicsFoundException.class)
    public ResponseEntity<MessageResponse> noNodeCharacteristicsFoundExceptionHandler(final NoNodeCharacteristicsFoundException ex) {
        logError(ex);
        headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
        return new ResponseEntity<>(new MessageResponse(ex.getMessage()), headers, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Throwable.class)
    public ResponseEntity<MessageResponse> genericExceptionHandler(final Throwable throwable) {
        String errorRef = logError(throwable);
        headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
        return new ResponseEntity<>(new MessageResponse(throwable.getMessage()), headers, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    public ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatus status, WebRequest request) {
        headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
        if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
            request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
        }

        String errorRef = logError(ex);

        return new ResponseEntity<Object>(new MessageResponse(status.getReasonPhrase() + COLON + errorRef), headers, status);
    }

    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex, HttpHeaders headers, HttpStatus status, WebRequest request) {
        HashMap<String, String> response = new HashMap<>();
        response.put("timestamp", String.valueOf(Instant.now().toEpochMilli()));
        response.put("status", "404");
        response.put("message", "");
        response.put("error", "Not Found");
        response.put("path", ex.getRequestURL());
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(response, headers, HttpStatus.NOT_FOUND);
    }

    private String logError(Throwable ex) {
        String errorRef = "Error Reference: " + UUID.randomUUID();

        logger.error(errorRef, ex);

        return errorRef;
    }
}