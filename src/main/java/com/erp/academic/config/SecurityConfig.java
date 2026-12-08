
package com.erp.academic.config;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.core.user.OAuth2UserAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public GrantedAuthoritiesMapper userAuthoritiesMapper() {
        return authorities -> {
            Set<GrantedAuthority> mappedAuthorities = new HashSet<>();

            for (GrantedAuthority authority : authorities) {
                if (authority instanceof OAuth2UserAuthority oauthAuthority) {

                    Map<String, Object> attributes = oauthAuthority.getAttributes();
                    String email = (String) attributes.get("email");

                    if ("tirthgojariya23@gmail.com".equalsIgnoreCase(email)) {
                        mappedAuthorities.add(
                            new SimpleGrantedAuthority("ROLE_ADMIN")
                        );
                    } else {
                        mappedAuthorities.add(
                            new SimpleGrantedAuthority("ROLE_USER")
                        );
                    }

                } else {
                    mappedAuthorities.add(authority);
                }
            }

            return mappedAuthorities;
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            GrantedAuthoritiesMapper userAuthoritiesMapper) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/css/**", "/js/**", "/access-denied").permitAll()
                .requestMatchers(HttpMethod.POST,
                    "/rooms/allocate",
                    "/rooms/modify",
                    "/rooms/vacate"
                ).hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(userInfo -> userInfo
                    .userAuthoritiesMapper(userAuthoritiesMapper)
                )
            )
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/access-denied")
            )
            .csrf(csrf -> csrf
                .csrfTokenRepository(
                    CookieCsrfTokenRepository.withHttpOnlyFalse()
                )
            );

        return http.build();
    }
}
