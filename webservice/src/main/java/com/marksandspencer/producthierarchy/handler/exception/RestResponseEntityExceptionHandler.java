package com.marksandspencer.producthierarchy.handler.exception;


import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.util.WebUtils;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.UUID;

@ControllerAdvice
public class RestResponseEntityExceptionHandler extends ResponseEntityExceptionHandler {

	private static final String COLON = "  :  ";

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@ExceptionHandler(Exception.class)
	public ResponseEntity<MessageResponse> handleException(final Exception ex) {
		String errorRef = logError(ex);
		return new ResponseEntity<>(new MessageResponse(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase() + "  :  " + errorRef), HttpStatus.INTERNAL_SERVER_ERROR);
	}


	@ExceptionHandler(NoNodeFoundException.class)
	public ResponseEntity<MessageResponse> noProductFoundExceptionHandler(final NoNodeFoundException ex) {
		logger.info("Error message: {}", ex.getMessage());
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(ValidationException.class)
	public ResponseEntity<MessageResponse> noProductFoundExceptionHandler(final ValidationException ex) {
		logInfo(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(Throwable.class)
 	public ResponseEntity<MessageResponse> genericExceptionHandler(final Throwable throwable) {
		String errorRef = logError(throwable);
		return new ResponseEntity<>(new MessageResponse(throwable.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
	}


	@Override
	public ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
															 HttpHeaders headers, HttpStatus status, WebRequest request) {
		if (HttpStatus.INTERNAL_SERVER_ERROR.equals(status)) {
			request.setAttribute(WebUtils.ERROR_EXCEPTION_ATTRIBUTE, ex, WebRequest.SCOPE_REQUEST);
		}
		String errorRef = logError(ex);
		return new ResponseEntity<Object>(new MessageResponse(status.getReasonPhrase() + "  :  " + errorRef), headers, status);
	}

	@Override
	protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex, HttpHeaders headers, HttpStatus status, WebRequest request) {
		logInfo(ex);
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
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
		return new ResponseEntity<>(new MessageResponse(ex.getMessage() + COLON + infoRef), HttpStatus.BAD_REQUEST);
	}
//TODO: Remove handleHttpMediaTypeNotSupported function during Springboot upgrade
}

