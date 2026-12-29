package com.attpkt5.onevoice27.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.stereotype.Component;

import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

@Component
public class MobileNavFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String uri = req.getRequestURI();

        // Only wrap HTML page requests (skip static assets & login)
        if (uri.endsWith(".css") || uri.endsWith(".js") || uri.endsWith(".png")
                || uri.endsWith(".json") || uri.contains("/login") || uri.contains("/export")) {
            chain.doFilter(request, response);
            return;
        }

        CharResponseWrapper wrappedResponse = new CharResponseWrapper((HttpServletResponse) response);
        chain.doFilter(request, wrappedResponse);

        String contentType = response.getContentType();
        if (contentType != null && contentType.contains("text/html")) {
            String html = wrappedResponse.toString();
            if (html.contains("</body>")) {
                html = html.replace("</body>", "<script src=\"/mobile-m3.js\"></script>\n</body>");
            }
            byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
            response.setContentLength(bytes.length);
            response.getOutputStream().write(bytes);
        } else {
            byte[] raw = wrappedResponse.toString().getBytes(StandardCharsets.UTF_8);
            response.getOutputStream().write(raw);
        }
    }

    private static class CharResponseWrapper extends HttpServletResponseWrapper {
        private final CharArrayWriter writer = new CharArrayWriter();

        public CharResponseWrapper(HttpServletResponse response) {
            super(response);
        }

        @Override
        public PrintWriter getWriter() {
            return new PrintWriter(writer);
        }

        @Override
        public String toString() {
            return writer.toString();
        }
    }
}
