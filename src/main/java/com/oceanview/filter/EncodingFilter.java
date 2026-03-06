package com.oceanview.filter;

import jakarta.servlet.*;
import java.io.IOException;

/**
 * EncodingFilter - Sets UTF-8 encoding for all requests and responses.
 */
public class EncodingFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        chain.doFilter(request, response);
    }
}
