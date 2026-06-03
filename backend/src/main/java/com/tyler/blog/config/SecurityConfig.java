package com.tyler.blog.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    "/login", "/register",
                    "/userPost/login", "/userPost/register",
                    "/userPost/sendVerificationCode", "/userPost/verifyCode",
                    "/userPost/resetPassword",
                    "/api/users/login", "/api/users/register",
                    "/api/users/verification-code", "/api/users/verification-code/verify",
                    "/api/users/password/reset",
                    "/api/captcha/generate", "/api/captcha/verify",
                    "/userPost/submit",
                    "/userPost/report/submit",
                    "/api/report/submit",
                    "/api/submit"
                ).permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/users/me", "/api/users/me/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/users").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/users/*").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/users/*").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/files/*/read/increment").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/files/me", "/api/files/me/count").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/files/upload").authenticated()
                .requestMatchers("/api/files/*/likes/*").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/files/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/files/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/files", "/api/files/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/articles/me", "/api/articles/me/count").authenticated()
                .requestMatchers("/api/articles/*/likes/*").authenticated()
                .requestMatchers("/api/articles/*/comments/*").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/articles", "/api/articles/**").permitAll()
                .requestMatchers("/api/categories", "/api/tags").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/comments", "/api/comments/**").permitAll()
                .requestMatchers("/userPost/getUserInfo/**", "/userPost/getOtherUserInfo/**").permitAll()
                .requestMatchers("/api/articles/author/**", "/api/files/user/**").permitAll()
                .requestMatchers("/api/articles/count/author/**", "/api/files/count/author/**").permitAll()
                .requestMatchers("/api/articles/*/views/*").permitAll()
                .requestMatchers("/api/articles/category/13").permitAll()
                .requestMatchers("/pexels/**").permitAll()
                .requestMatchers("/api/article-logs/**").permitAll()
                .requestMatchers("/ws/**").permitAll()
                .requestMatchers("/fileCategories", "/fileCategories/**").permitAll()
                .requestMatchers("/api/file-extensions/**").permitAll()
                .requestMatchers("/api/messages/**").authenticated()
                .requestMatchers("/userPost/all").authenticated()
                .requestMatchers("/userPost/updateBackUrl").authenticated()
                .requestMatchers("/api/auth/**").authenticated()
                .requestMatchers("/api/admin/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/articles").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/articles/draft").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/articles/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/articles/**").authenticated()
                .requestMatchers("/api/comments/**").authenticated()
                .requestMatchers("/userPost/updateUserInfo", "/userPost/updateAvatar").authenticated()
                .requestMatchers("/api/tags/batch").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable);
        
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
