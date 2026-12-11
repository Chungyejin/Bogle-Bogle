package com.bogle.ingredientvillage.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. REST API / 테스트 환경일 경우 CSRF 비활성화 (필요에 따라 설정)
                .csrf(AbstractHttpConfigurer::disable)

                // 2. 접근 권한 설정
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login", "/join",
                                "/css/**", "/js/**", "/images/**", "/img/**",
                                "/style.css", "/common.css"

                        ).permitAll()
                        .anyRequest().authenticated()
                )

                // 3. Form 로그인 설정
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login") // index.html의 form action(/login)과 일치시킴
                        .defaultSuccessUrl("/home.html", true) // 로그인 성공 시 이동 경로
                        .failureUrl("/login?error=true") // 로그인 실패 시 이동 경로
                        .permitAll()
                )

                // 4. 로그아웃 설정
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                );

        return http.build();
    }
}