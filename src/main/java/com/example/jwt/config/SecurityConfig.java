package com.example.jwt.config;

import com.example.jwt.filter.CustomTokenFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


import java.util.Arrays;


@Configuration
public class SecurityConfig {

    @Bean
    public FilterRegistrationBean<CustomTokenFilter> tokenFilterRegistration(CustomTokenFilter filter) {
        FilterRegistrationBean<CustomTokenFilter> registration = new FilterRegistrationBean<>(filter);
        // Chỉ chạy trong Spring Security, không đăng ký lần nữa như servlet filter.
        registration.setEnabled(false);
        return registration;
    }



        @Bean
        public CorsConfigurationSource corsConfigurationSource() {

            CorsConfiguration configuration = new CorsConfiguration();

            // Cho phép Frontend truy cập
            configuration.setAllowedOrigins(Arrays.asList(
                    "http://127.0.0.1:5500",
                    "http://localhost:5500"
            ));

            // Cho phép HTTP Methods
            configuration.setAllowedMethods(Arrays.asList(
                    "GET",
                    "POST",
                    "PUT",
                    "DELETE",
                    "PATCH",
                    "OPTIONS"
            ));

            // Cho phép các HTTP Headers
            configuration.setAllowedHeaders(Arrays.asList(
                    "Authorization",
                    "Content-Type",
                    "X-Requested-With",
                    "X-Request-ID"
            ));

            // Cho phép expose response headers
            configuration.setExposedHeaders(Arrays.asList("X-Checksum-SHA256",
                    "Authorization",
                    "X-Request-ID"
            ));

            // Nếu sử dụng Cookie thì bật true.
            // Nếu chỉ sử dụng JWT Bearer Token thì có thể để false.
            configuration.setAllowCredentials(false);

            // Thời gian cache kết quả preflight (giây)
            configuration.setMaxAge(3600L);

            UrlBasedCorsConfigurationSource source =
                    new UrlBasedCorsConfigurationSource();

            source.registerCorsConfiguration("/**", configuration);

            return source;
        }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, CustomTokenFilter customTokenFilter, CorsConfigurationSource corsConfigurationSource) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(cors ->cors.configurationSource(corsConfigurationSource))
                .authorizeHttpRequests(authorize -> authorize
                        // Giữ đúng lỗi 404/405/415, không biến lỗi của controller thành 401.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/products").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/products").permitAll()
                        .anyRequest().authenticated()

                )
                .httpBasic(httpBasic -> httpBasic.disable())
                .formLogin(formLogin -> formLogin.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                        {
                            response.setStatus(401);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"code\":401,\"message\":\"Thiếu Bearer token hợp lệ trong header Authorization.\"}");
                        })
                        .accessDeniedHandler((request, response, deniedException) -> {
                            response.setStatus(403);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"code\":403,\"message\":\"Bạn không có quyền truy cập.\"}");
                        }))
                .addFilterBefore(customTokenFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
