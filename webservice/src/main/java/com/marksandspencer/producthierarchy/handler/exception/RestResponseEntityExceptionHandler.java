package com.marksandspencer.producthierarchy.handler.exception;


import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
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

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private static final String CONTENTTYPE = "Content-Type";

	private static final String CONTENTTYPE_VAL = "application/json; charset=UTF-8";

	HttpHeaders headers = new HttpHeaders();


	@ExceptionHandler(Exception.class)
	public ResponseEntity<MessageResponse> handleException(final Exception ex) {
		String errorRef = logError(ex);
		headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
		return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + COLON + errorRef), headers, HttpStatus.INTERNAL_SERVER_ERROR);
	}


	@ExceptionHandler(NoNodeFoundException.class)
	public ResponseEntity<MessageResponse> noProductFoundExceptionHandler(final NoNodeFoundException ex) {
		logger.info("Error message: {}", ex.getMessage());
		String errorRef = logInfo(ex);
		headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), headers, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<MessageResponse> validationExceptionHandler(final ValidationException ex) {
		String errorRef = logInfo(ex);
		headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), headers, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(Throwable.class)
 	public ResponseEntity<MessageResponse> genericExceptionHandler(final Throwable throwable) {
		String errorRef = logError(throwable);
		headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
		return new ResponseEntity<>(new MessageResponse(throwable.getMessage()), headers, HttpStatus.INTERNAL_SERVER_ERROR);
	}


	@Override
	public ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
															 HttpHeaders headers, HttpStatus status, WebRequest request) {
		headers.add(CONTENTTYPE, CONTENTTYPE_VAL);
		if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
			request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
		}
		String errorRef = logError(ex);
		headers.setContentType(MediaType.APPLICATION_JSON);
		return new ResponseEntity<Object>(new MessageResponse(status.getReasonPhrase() + "  :  " + errorRef), headers, status);
	}

	private String logError(Throwable ex) {
		String errorRef = "Error Reference: " + UUID.randomUUID();
		logger.error(errorRef, ex);
		return errorRef;
	}

	private String logInfo(Exception ex) {
		String infoRef = "Error Reference: " + UUID.randomUUID();
		logger.info(infoRef, ex);
		return infoRef;
	}

	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatus status, WebRequest request) {
		String infoRef = logInfo(ex);
		headers.setContentType(MediaType.APPLICATION_JSON);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), headers, HttpStatus.BAD_REQUEST);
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
}

