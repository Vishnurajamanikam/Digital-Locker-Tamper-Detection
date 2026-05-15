package com.digitallocker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.List;

/**
 * Security Configuration
 * 
 * Configures Spring Security to work with our custom session-based
 * Lock File authentication. We use a custom filter to bridge our
 * HttpSession-based auth with Spring Security's context.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for REST API
                .csrf(csrf -> csrf.disable())
                // Allow all requests (our custom filter and controllers handle auth)
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll())
                // Add our custom session-auth filter
                .addFilterBefore(new SessionAuthFilter(), BasicAuthenticationFilter.class)
                // Disable default form login and basic auth
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    /**
     * Custom filter that bridges HttpSession (Lock File) with Spring Security
     * context.
     * If a user is logged in via our AuthController, this filter sets up the
     * SecurityContext so that Spring Security recognizes the authenticated session.
     */
    static class SessionAuthFilter implements Filter {
        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {

            HttpServletRequest httpRequest = (HttpServletRequest) request;
            Object user = httpRequest.getSession(false) != null
                    ? httpRequest.getSession(false).getAttribute("user")
                    : null;

            if (user != null) {
                String role = (String) httpRequest.getSession().getAttribute("userRole");
                String email = (String) httpRequest.getSession().getAttribute("userEmail");

                List<SimpleGrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + (role != null ? role : "USER")));

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(email, null,
                        authorities);
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

            chain.doFilter(request, response);
        }
    }
}
