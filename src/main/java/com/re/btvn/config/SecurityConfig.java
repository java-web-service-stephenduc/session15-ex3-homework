package com.re.btvn.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/").permitAll() // Cho phép truy cập công khai đường dẫn gốc '/'
                        .anyRequest().authenticated()     // Yêu cầu xác thực cho tất cả các đường dẫn khác
                )
                .formLogin(form -> form.permitAll())     // Bật tính năng form login mặc định
                .logout(logout -> logout.permitAll())   // Bật tính năng logout mặc định
                .httpBasic(httpBasic -> {});             // Bật Basic Auth phục vụ kiểm thử
        return http.build();
    }
}

