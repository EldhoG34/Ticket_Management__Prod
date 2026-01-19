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
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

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
                        // Public access for login and static resources
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/", "/home").permitAll()
                        
                        // Web UI routes
                        .requestMatchers("/employee/**").hasAnyRole("EMPLOYEE", "ADMIN", "MANAGER")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/manager/**").hasAnyRole("MANAGER", "ADMIN")
                        
                        // API endpoints - keep existing security
                        .requestMatchers(HttpMethod.GET,"/api/users/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,"/api/service-requests/status/{id}").hasRole("MANAGER")
                        .requestMatchers(HttpMethod.PATCH,"/api/service-requests/{id}").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.GET,"/api/service-requests/my").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.DELETE,"/api/users/id").hasRole("EMPLOYEE")
                        .requestMatchers(HttpMethod.GET,"/api/service-requests/status/{status}").hasRole("MANAGER")


                        .requestMatchers("/admin/users").hasRole("ADMIN")
                        .requestMatchers("/admin/audit-logs").hasRole("ADMIN")
                        .requestMatchers("/admin/assignments").hasRole("ADMIN")
                        .requestMatchers("/admin/categories/create").hasRole("ADMIN")
                        .requestMatchers("/admin/roles/create").hasRole("ADMIN")
                        .requestMatchers("/admin/users/create").hasRole("ADMIN")
                        .requestMatchers("/admin/tickets").hasRole("ADMIN")
                        .requestMatchers("/admin/reassign").hasRole("ADMIN")
                        
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(authenticationSuccessHandler())
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            // Get the first authority (role) from the authentication
            String role = authentication.getAuthorities().stream()
                    .map(auth -> auth.getAuthority())
                    .findFirst()
                    .orElse("ROLE_EMPLOYEE");
            
            // Remove ROLE_ prefix if present for comparison
            String roleName = role.startsWith("ROLE_") ? role.substring(5) : role;
            roleName = roleName.toUpperCase();
            
            // Redirect based on role
            if (roleName.equals("ADMIN")) {
                response.sendRedirect("/admin/dashboard");
            } else if (roleName.equals("MANAGER")) {
                response.sendRedirect("/manager/dashboard");
            } else {
                response.sendRedirect("/employee/dashboard");
            }
        };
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
