package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
//import org.springframework.boot.autoconfigure.web.ErrorAttributes;
//import org.springframework.boot.autoconfigure.web.ErrorController;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
//import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.context.request.ServletWebRequest;
//import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Controller
@ControllerAdvice
@RequestMapping("${server.error.path:${error.path:/error}}")
//@RequestMapping(value = "/error", produces = MediaType.APPLICATION_JSON_VALUE)
public class LoggingErrorControllerProductHierarchy implements ErrorController {

	private final ErrorAttributes errorAttributes;

	private final ServerProperties serverProperties;

	Logger logger = LoggerFactory.getLogger(LoggingErrorControllerProductHierarchy.class);

	public LoggingErrorControllerProductHierarchy(final ServerProperties serverProperties, final ErrorAttributes errorAttributes) {
		this.errorAttributes = errorAttributes;
		this.serverProperties = serverProperties;
	}

	@Override
	public String getErrorPath() {
		return serverProperties.getError().getPath();
	}

	@RequestMapping(produces = {MediaType.APPLICATION_JSON_VALUE})
	public @ResponseBody MessageResponse handleException(final HttpServletRequest request) {
		final WebRequest webRequest = new ServletWebRequest(request);
		final Map<String, Object> props = this.errorAttributes.getErrorAttributes(webRequest, false);
		props.forEach((k, v) -> {
			logger.info("key->" + k + ";value->" + v.toString());
		});
		return new MessageResponse(((String) props.get("message")));
	}
}
