package edu.itc.shop.config;

import tools.jackson.databind.ObjectMapper;
import edu.itc.shop.security.RequestIdFilter;
import edu.itc.shop.web.ApiExceptionHandler;
import java.io.IOException;
import java.net.URI;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationEventPublisher;
import org.springframework.security.authorization.SpringAuthorizationEventPublisher;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, ObjectMapper objectMapper,
                            JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        BearerTokenAuthenticationEntryPoint bearer = new BearerTokenAuthenticationEntryPoint();
        AuthenticationEntryPoint authenticationEntryPoint = (request, response, exception) -> {
            bearer.commence(request, response, exception);
            String detail = exception instanceof OAuth2AuthenticationException
                    ? "Token expired or invalid"
                    : "Authentication required";
            writeProblem(objectMapper, request.getRequestURI(), response, HttpStatus.UNAUTHORIZED,
                    "Unauthorized", detail);
        };

        AccessDeniedHandler accessDeniedHandler = (request, response, exception) ->
                writeProblem(objectMapper, request.getRequestURI(), response, HttpStatus.FORBIDDEN,
                        "Forbidden", "Access denied");

        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/api/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/api/products/**").permitAll()   // curl -I
                        .requestMatchers(HttpMethod.GET, "/products/*/reviews.html").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/orders/*/ship").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().denyAll())
                .cors(Customizer.withDefaults())   // uses the corsConfigurationSource bean from CorsConfig
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31_536_000)
                                // Spring sends HSTS only over HTTPS by default; send it always so the local
                                // curl check shows it (browsers ignore HSTS received over plain HTTP anyway)
                                .requestMatcher(AnyRequestMatcher.INSTANCE))
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self'; frame-ancestors 'none'; object-src 'none'"))
                        .referrerPolicy(referrer -> referrer.policy(ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))
                .formLogin(form -> form.disable())
                // CSRF disabled: this chain accepts Bearer tokens only, never cookies, so there is no
                // ambient credential a cross-site request could ride on (see docs/csrf.md).
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                // before token authentication (so also before AuthorizationFilter):
                // every log line, including rejected tokens, carries the request id
                .addFilterBefore(new RequestIdFilter(), BearerTokenAuthenticationFilter.class);
        return http.build();
    }

    // publishes AuthorizationDeniedEvent for URL and method-security denials (logged by SecurityEventLogger)
    @Bean
    AuthorizationEventPublisher authorizationEventPublisher(ApplicationEventPublisher publisher) {
        return new SpringAuthorizationEventPublisher(publisher);
    }

    private static void writeProblem(ObjectMapper objectMapper, String requestUri, HttpServletResponse response,
            HttpStatus status, String title, String detail) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        var problem = ApiExceptionHandler.problem(status, title, detail);
        problem.setInstance(URI.create(requestUri));
        objectMapper.writeValue(response.getOutputStream(), problem);
    }
}