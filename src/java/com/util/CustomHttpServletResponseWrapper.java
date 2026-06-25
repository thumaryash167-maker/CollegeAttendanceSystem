package com.util;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;
import java.io.CharArrayWriter;
import java.io.PrintWriter;

public class CustomHttpServletResponseWrapper
        extends HttpServletResponseWrapper {

    private final CharArrayWriter writer;

    public CustomHttpServletResponseWrapper(
            HttpServletResponse response,
            CharArrayWriter writer
    ) {
        super(response);
        this.writer = writer;
    }

    @Override
    public PrintWriter getWriter() {
        return new PrintWriter(writer);
    }
}
