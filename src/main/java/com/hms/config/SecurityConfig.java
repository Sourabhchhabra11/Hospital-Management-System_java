package com.hms.config;
import com.hms.repository.UserRepository;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {
    @Bean SecurityFilterChain security(HttpSecurity http, FlaskSessionCodec codec, UserRepository users,
            @Value("${hms.session-cookie-secure:false}") boolean secure) throws Exception {
        return http.csrf(c -> c.disable()).cors(c -> c.disable())
            .formLogin(c -> c.disable()).httpBasic(c -> c.disable()).logout(c -> c.disable())
            .requestCache(c -> c.disable())
            .headers(c -> c.disable())
            .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(new FlaskSessionFilter(codec, users, secure), UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(c -> c.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(ProtectedRoutes::matches).authenticated()
                .anyRequest().permitAll())
            .exceptionHandling(c -> c.authenticationEntryPoint((request, response, exception) -> {
                FlaskSession.of(request).flash("Please log in to access this page.", "message");
                String next = request.getRequestURI() + (request.getQueryString() == null ? "" : "?" + request.getQueryString());
                FlaskRedirectResolver.send(request, response, "/login?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8));
            })).build();
    }
}
