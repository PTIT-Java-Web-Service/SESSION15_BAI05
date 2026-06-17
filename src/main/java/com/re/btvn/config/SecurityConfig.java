package com.re.btvn.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Vô hiệu hóa CSRF cho REST API không trạng thái (stateless)
                .csrf(csrf -> csrf.disable())
                
                .authorizeHttpRequests(authorize -> authorize
                        // Cho phép truy cập công khai không cần xác thực tới các endpoint auth
                        .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                        
                        // Cho phép truy cập công khai tới đường dẫn gốc '/'
                        .requestMatchers("/", "/public/**").permitAll()
                        
                        // Yêu cầu xác thực cho tất cả các request khác
                        .anyRequest().authenticated()
                )
                
                // Vô hiệu hóa form login mặc định
                .formLogin(form -> form.disable())
                
                // Bật HTTP Basic để hỗ trợ kiểm thử API
                .httpBasic(httpBasic -> {});
                
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
