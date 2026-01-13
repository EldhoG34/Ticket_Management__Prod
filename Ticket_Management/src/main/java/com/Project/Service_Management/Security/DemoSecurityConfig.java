package com.Project.Service_Management.Security;

import com.Project.Service_Management.Service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class DemoSecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.GET,"/api/users/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,"/api/service-requests/status/{id}").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PATCH,"/api/service-requests/{id}").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.GET,"/api/service-requests/my").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.PATCH,"/api/service-requests/{id}").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.DELETE,"/api/users/id").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.GET,"/api/service-requests/status/{status}").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PATCH,"/api/service-requests/{id}/assign").hasRole("ADMIN")


                                .requestMatchers(HttpMethod.GET, "/api/users","/api/service-requests").hasAnyAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/service-requests").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users","/api/roles","/api/request-assignments").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.PATCH,"/api/service-requests").permitAll()
                        .requestMatchers(HttpMethod.DELETE,"/api/users","/api/service-requests").hasAuthority("ROLE_ADMIN")
                        //.requestMatchers(HttpMethod.GET,).hasAuthority("ROLE_ADMIN")
                        .anyRequest().authenticated()
                )

                .httpBasic(httpSecurityHttpBasicConfigurer -> {});

        // Spring Security 6.x automatically uses UserDetailsService and PasswordEncoder beans
        // No need to manually configure DaoAuthenticationProvider

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
