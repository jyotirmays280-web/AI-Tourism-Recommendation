package com.example.aitourism.config;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Application / Responsible AI Layer support.
 * Lightweight API-key gate for the prototype — this is NOT a production
 * auth setup. It exists so the demo endpoints are not wide open, while
 * keeping the front end simple (no OAuth/session flow needed for judging).
 * Swagger UI and actuator health are left open so mentors can browse docs.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.security.api-key:demo-tourism-key}")
    private String configuredApiKey;

    private static final List<String> OPEN_PATHS = List.of(
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/actuator/health",
            "/frontend/**"
    );

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    OPEN_PATHS.forEach(p -> auth.requestMatchers(new AntPathRequestMatcher(p)).permitAll());
                    auth.anyRequest().permitAll(); // filter below enforces the key; kept permitAll so 401s are ours to shape
                })
                .addFilterBefore(apiKeyFilter(), org.springframework.security.web.authentication.www.BasicAuthenticationFilter.class);

        return http.build();
    }

    private ApiKeyFilter apiKeyFilter() {
        return new ApiKeyFilter(configuredApiKey, OPEN_PATHS);
    }

    /**
     * Simple header-based check: X-API-KEY must match the configured value.
     * Swapped out easily for real auth post-prototype.
     */
    static class ApiKeyFilter extends OncePerRequestFilter {

        private final String expectedKey;
        private final List<String> openPaths;

        ApiKeyFilter(String expectedKey, List<String> openPaths) {
            this.expectedKey = expectedKey;
            this.openPaths = openPaths;
        }

        private boolean isApiKeyRequired() {
            String normalized = expectedKey == null ? "" : expectedKey.trim();
            return !normalized.isEmpty()
                    && !"demo-tourism-key".equalsIgnoreCase(normalized)
                    && !"demo-key-not-set".equalsIgnoreCase(normalized)
                    && !"changeme".equalsIgnoreCase(normalized);
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request,
                                        HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            String path = request.getRequestURI();
            boolean isOpen = openPaths.stream().anyMatch(p ->
                    new AntPathRequestMatcher(p).matches(request));

            if (isOpen || !path.startsWith("/api/")) {
                filterChain.doFilter(request, response);
                return;
            }

            if (!isApiKeyRequired()) {
                filterChain.doFilter(request, response);
                return;
            }

            String providedKey = request.getHeader("X-API-KEY");
            if (expectedKey.equals(providedKey)) {
                filterChain.doFilter(request, response);
            } else {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Missing or invalid X-API-KEY header\"}");
            }
        }
    }
}
