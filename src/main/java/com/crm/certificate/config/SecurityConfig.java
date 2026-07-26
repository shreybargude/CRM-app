package com.crm.certificate.config;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.withUsername("admin")
            .password(passwordEncoder.encode("admin123"))
            .roles("ADMIN", "OPERATOR", "VIEWER")
            .build();
        UserDetails operator = User.withUsername("operator")
            .password(passwordEncoder.encode("operator123"))
            .roles("OPERATOR", "VIEWER")
            .build();
        UserDetails viewer = User.withUsername("viewer")
            .password(passwordEncoder.encode("viewer123"))
            .roles("VIEWER")
            .build();
        return new InMemoryUserDetailsManager(List.of(admin, operator, viewer));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    AntPathRequestMatcher.antMatcher("/"),
                    AntPathRequestMatcher.antMatcher("/login"),
                    AntPathRequestMatcher.antMatcher("/error"),
                    AntPathRequestMatcher.antMatcher("/css/**"),
                    AntPathRequestMatcher.antMatcher("/js/**"),
                    AntPathRequestMatcher.antMatcher("/images/**"),
                    AntPathRequestMatcher.antMatcher("/webjars/**"),
                    AntPathRequestMatcher.antMatcher("/h2-console/**")
                )
                .permitAll()
                .requestMatchers(
                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/new"),
                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/create")
                )
                .hasAnyRole("OPERATOR", "ADMIN")
                .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/certificates"))
                .hasAnyRole("OPERATOR", "ADMIN")
                .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/*/edit"))
                .hasAnyRole("OPERATOR", "ADMIN")
                .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/certificates/*/edit"))
                .hasAnyRole("OPERATOR", "ADMIN")
                .requestMatchers(
                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/*/pdf"),
                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/*/pdf/download"),
                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/*/pdf/print")
                )
                .hasAnyRole("OPERATOR", "ADMIN")
                .requestMatchers(
                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/*/files/*/preview"),
                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/*/files/*/download"),
                    AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/certificates/*/files/*/print")
                )
                .hasAnyRole("OPERATOR", "ADMIN")
                .requestMatchers(AntPathRequestMatcher.antMatcher("/certificates/manual/**"))
                .hasAnyRole("OPERATOR", "ADMIN")
                .requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/certificates/*/archive"))
                .hasAnyRole("ADMIN")
                .requestMatchers(AntPathRequestMatcher.antMatcher("/verify/**"))
                .hasAnyRole("OPERATOR", "ADMIN")
                .requestMatchers(AntPathRequestMatcher.antMatcher("/certificates/**"))
                .authenticated()
                .requestMatchers(
                    AntPathRequestMatcher.antMatcher("/admin"),
                    AntPathRequestMatcher.antMatcher("/admin/**")
                )
                .hasRole("ADMIN")
                .anyRequest()
                .authenticated())
            .formLogin(Customizer.withDefaults())
            .httpBasic(Customizer.withDefaults())
            .csrf(csrf -> csrf.ignoringRequestMatchers(AntPathRequestMatcher.antMatcher("/h2-console/**")))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }
}

