package com.dxvalley.crowdfunding.security.configuration;

import com.dxvalley.crowdfunding.security.jwt.JwtAuthenticationFilter;
import com.dxvalley.crowdfunding.security.jwt.JwtAuthorizationFilter;
import com.dxvalley.crowdfunding.security.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@EnableWebSecurity
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
    private final CustomUserDetailsService customUserDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationConfiguration authenticationConfiguration;

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(customUserDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
        return daoAuthenticationProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

//        in .csrf().ignoringRequestMatchers("*") allow url like user registration, login, ... that are public and cannot bring harm

        // Configure JWT Authentication Filter
        JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(authenticationManager(authenticationConfiguration));
        // Accept /api/login too, so the frontend uses one path locally and behind the nginx proxy
        jwtAuthenticationFilter.setRequiresAuthenticationRequestMatcher(new OrRequestMatcher(
                new AntPathRequestMatcher("/login", "POST"),
                new AntPathRequestMatcher("/api/login", "POST")));

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors()
                .and()
                .authenticationProvider(authenticationProvider())
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeHttpRequests(auth -> {
                    // Public endpoints - no authentication required
                    auth.requestMatchers(
                            "/login",
                            "/api/login",
                            "/api/token/refresh",
                            "/api/users/register",
                            "/api/token/**",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**",
                            "/v3/api-docs",
                            "/swagger-resources/**",
                            "/webjars/**",
                            "/admin/campaigns/**",
                            "/admin/statistics/**",
                            "/admin/users/**",
                            "/uploads/**",  // Allow public access to uploaded files
                            "/api/campaigns/**",  // Allow public access to all campaign endpoints (GET requests)
                            "/api/payment-gateways/**",  // Allow public access to payment gateways
                            "/api/setting/**",  // Allow public access to settings
                            "/api/payment/account-2-account/initiate",  // Allow public access to account-2-account payment initiation
                            "/api/payment/account-2-account/pay",  // Allow public access to account-2-account payment
                            "/api/payment/payWithEbirr",  // Allow public access to Ebirr payment
                            "/api/payment/simulate"  // Temporary: simulated donations (no gateway)
                            
                    ).permitAll();
                    
                    // All other endpoints require authentication
                    auth.anyRequest().authenticated();
                })
                .addFilter(jwtAuthenticationFilter)
                .addFilterBefore(new JwtAuthorizationFilter(), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    // Used by .cors() so CORS headers are applied in the security filter chain (covers /login too)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("*"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

}