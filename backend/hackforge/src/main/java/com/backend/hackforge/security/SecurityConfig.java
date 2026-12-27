package com.backend.hackforge.security;

import com.backend.hackforge.repository.UserRepository;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService, UserRepository userRepository) throws Exception{
        JwtAuthenticationFilter jwtFilter=new JwtAuthenticationFilter(jwtService,userRepository);
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf->csrf.disable())
                .formLogin(form->form.disable())
                .httpBasic(basic->basic.disable())
                .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth->auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.POST,"/api/auth/login","/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET,"/api/users/judges","/api/hackathons/{id}/judges").hasRole("ORGANIZER")
                        .requestMatchers(HttpMethod.PUT,"/api/hackathons/{id}", "/api/hackathons/{id}/details").hasRole("ORGANIZER")
                        .requestMatchers(HttpMethod.POST,"/api/hackathons").hasRole("ORGANIZER")
                        .requestMatchers(HttpMethod.GET,"/api/hackathons/mine","/api/hackathons/{id}/submissions").hasAnyRole("JUDGE","ORGANIZER")
                        .requestMatchers(HttpMethod.GET,"/api/hackathons","/api/hackathons/{id}").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(exception->exception
                        .authenticationEntryPoint((request, response, e) -> response.setStatus(
                                HttpServletResponse.SC_UNAUTHORIZED
                        ))
                        .accessDeniedHandler(((request, response, accessDeniedException) ->
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN))
                        ))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
                return http.build();
    }

    @Bean
    public UrlBasedCorsConfigurationSource corsConfigurationSource(
            @Value("${hackforge.frontend-origin:http://localhost:5173}") String frontendOrigin) {
        CorsConfiguration configuration=new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(frontendOrigin));
        configuration.setAllowedMethods(
                List.of("GET","PUT","POST","DELETE","PATCH")
        );
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**",configuration);
        return source;
    }
}

