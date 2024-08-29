package com.marksandspencer.producthierarchy.configuration;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;

public class SlashFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequestWrapper requestWrapper = new HttpServletRequestWrapper((HttpServletRequest) request) {
            @Override
            public String getRequestURI() {
                String requestUri = super.getRequestURI();
                if (StringUtils.endsWith(requestUri, "/") && requestUri.length() > 1) {
                    return StringUtils.removeEnd(requestUri, "/");
                }
                if (StringUtils.contains(requestUri, "//")) {
                    return requestUri.replaceAll("//+", "/");
                }
                return requestUri;
            }
        };

        chain.doFilter(requestWrapper, response);
    }
}