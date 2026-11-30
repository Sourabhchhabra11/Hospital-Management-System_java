package com.hms.config;

import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URI;
import java.util.Locale;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.*;

/** Preserve Werkzeug 1.x redirect bodies and absolute Location headers. */
@Component
public class FlaskRedirectResolver implements ViewResolver,Ordered {
    @Override public int getOrder() {return Ordered.HIGHEST_PRECEDENCE;}
    @Override public View resolveViewName(String name,Locale locale) {
        if(!name.startsWith("redirect:")) return null;
        String location=name.substring(9);
        return (model,request,response) -> send(request,response,location);
    }
    public static void send(HttpServletRequest request,HttpServletResponse response,String location) throws IOException {
        String escaped=location.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&#34;").replace("'","&#39;");
        response.setStatus(302);
        response.setHeader("Location",URI.create(request.getRequestURL().toString()).resolve(location).toASCIIString());
        response.setContentType("text/html; charset=utf-8");
        response.getWriter().write("<!DOCTYPE HTML PUBLIC \"-//W3C//DTD HTML 3.2 Final//EN\">\n<title>Redirecting...</title>\n<h1>Redirecting...</h1>\n<p>You should be redirected automatically to target URL: <a href=\""+escaped+"\">"+escaped+"</a>.  If not click the link.");
    }
}
