package io.github.pulinmori.campussphere.auth;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwords() {

        return new BCryptPasswordEncoder(12);
    }

    // Google authentication
    @Bean
    @Order(1)
    @Profile("google")
    SecurityFilterChain google(
            HttpSecurity http,
            AuthService service
    ) throws Exception {

        return http

                .securityMatcher(
                        "/oauth2/**",
                        "/login/oauth2/**"
                )

                .authorizeHttpRequests(auth ->
                        auth.anyRequest().authenticated()
                )

                .oauth2Login(oauth -> oauth

                        .successHandler((request, response, auth) -> {

                            var session = request.getSession(false);

                            if (session != null) {
                                session.invalidate();
                            }

                            response.setHeader(
                                    "Cache-Control",
                                    "no-store"
                            );

                            response.setContentType(
                                    "text/plain;charset=UTF-8"
                            );

                            try {

                                String code = service.google(
                                        (OidcUser) auth.getPrincipal()
                                );

                                response.getWriter().write(
                                        "Exchange within 90 seconds:\n"
                                                + code
                                );

                            } catch (RuntimeException exception) {

                                response.setStatus(403);

                                response.getWriter().write(
                                        "Sign-in unavailable. "
                                                + "Check the original login method."
                                );
                            }
                        })

                        .failureHandler(
                                (request, response, exception) ->
                                        response.setStatus(401)
                        )
                )

                .build();
    }

    // JWT protected REST APIs
    @Bean
    @Order(2)
    SecurityFilterChain api(
            HttpSecurity http,
            JwtService jwt
    ) throws Exception {

        return http

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .csrf(csrf -> csrf.disable())

                .requestCache(cache -> cache.disable())

                .logout(logout -> logout.disable())

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/status"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/departments/**"
                        ).authenticated()

                        .requestMatchers(
                                "/api/v1/departments/**"
                        ).hasAnyRole(
                                "IT_ADMIN",
                                "SUPER_ADMIN"
                        )

                        .requestMatchers(
                                "/api/v1/me",
                                "/api/v1/auth/logout",
                                "/api/v1/admin/**"
                        ).authenticated()

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth -> oauth
                        .jwt(config -> config
                                .decoder(jwt.decoder())
                                .jwtAuthenticationConverter(
                                        jwt::authenticate
                                )
                        )
                )

                .build();
    }
}