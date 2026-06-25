package com.util;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.CharArrayWriter;

public class JspRenderUtil {

    public static String renderJsp(
            ServletContext context,
            HttpServletRequest request,
            HttpServletResponse response,
            String jspPath
    ) throws Exception {

        CharArrayWriter writer = new CharArrayWriter();

        CustomHttpServletResponseWrapper responseWrapper =
                new CustomHttpServletResponseWrapper(response, writer);

        RequestDispatcher rd = context.getRequestDispatcher(jspPath);
        rd.include(request, responseWrapper);

        return writer.toString();
    }
}
