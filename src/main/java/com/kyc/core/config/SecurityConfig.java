package com.kyc.core.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final CspFilter cspFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter, CspFilter cspFilter) {
        this.jwtFilter = jwtFilter;
        this.cspFilter = cspFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/webs/**").authenticated()  // Require JWT for /web/**
                        .anyRequest().permitAll()                     // Allow others
                )
                .formLogin(AbstractHttpConfigurer::disable)                    // ❌ Disable default login page
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public FilterRegistrationBean<CspFilter> cspFilterRegistration() {
        FilterRegistrationBean<CspFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(cspFilter);
        registrationBean.addUrlPatterns("/*");
        registrationBean.setOrder(2);
        return registrationBean;
    }

}



