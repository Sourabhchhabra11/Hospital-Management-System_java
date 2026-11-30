package com.hms.config;

import com.hms.repository.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;
import java.io.IOException;
import java.util.*;

public class FlaskSessionFilter extends OncePerRequestFilter {
    private final FlaskSessionCodec codec;
    private final UserRepository users;
    private final boolean secure;
    public FlaskSessionFilter(FlaskSessionCodec codec, UserRepository users, boolean secure) {
        this.codec = codec; this.users = users; this.secure = secure;
    }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String cookie = null;
        if (request.getCookies() != null) for (Cookie c : request.getCookies()) if (c.getName().equals("session")) cookie = c.getValue();
        FlaskSession session = new FlaskSession(codec.decode(cookie));
        request.setAttribute(FlaskSession.ATTRIBUTE, session);
        if (session.userId() != null) {
            users.findById(session.userId()).ifPresent(user -> {
                session.restore(user);
                var auth = new UsernamePasswordAuthenticationToken(user, null, List.of());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            });
        }
        var wrapped = new ContentCachingResponseWrapper(response);
        try {
            chain.doFilter(request, wrapped);
            if (session.modified) {
                String value = session.data.isEmpty() ? "" : codec.encode(session.data);
                wrapped.addHeader("Set-Cookie", "session=" + value + "; HttpOnly; Path=/" +
                        (session.data.isEmpty() ? "; Max-Age=0" : "") + (secure ? "; Secure" : ""));
            }
            if (!request.getRequestURI().startsWith("/static/")) wrapped.addHeader("Vary", "Cookie");
            if (request.getMethod().equals("HEAD")) response.setContentLength(wrapped.getContentSize());
            else wrapped.copyBodyToResponse();
        } finally { SecurityContextHolder.clearContext(); }
    }
}
