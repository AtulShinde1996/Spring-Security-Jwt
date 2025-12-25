package com.argo.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig  {
	@Autowired
	JwtFilter jwtFilter;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
	    http
//	    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
	    .cors(Customizer.withDefaults()) 
	        .csrf(csrf -> csrf.disable())
	        .authorizeHttpRequests(auth -> auth
	        		 .requestMatchers("/user/login").permitAll()
	        		 .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
	                .anyRequest().authenticated()
	        )
	        .sessionManagement(session ->
	        					session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
	    http.addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class);

	    return http.build();
	}

	
	@Bean
	public PasswordEncoder passwordEncode() {
		return new  BCryptPasswordEncoder();
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
	
//	@Bean
//	public CorsConfigurationSource corsConfigurationSource() {
//
//	    CorsConfiguration configuration = new CorsConfiguration();
//
//	    // Frontend URLs allowed
//	   // configuration.setAllowedOrigins(List.of("http://localhost:3000"));
//
//	    // HTTP methods allowed
//	    configuration.setAllowedMethods(List.of(
//	            "GET", "POST", "PUT", "DELETE", "OPTIONS"
//	    ));
//
//	    // Headers allowed
//	    configuration.setAllowedHeaders(List.of(
//	            "Authorization", "Content-Type"
//	    ));
//
//	    // Allow JWT token in header
//	    configuration.setExposedHeaders(List.of("Authorization"));
//
//	    // Allow cookies if needed
//	    configuration.setAllowCredentials(true);
//
//	    // Apply to all endpoints
//	    UrlBasedCorsConfigurationSource source =
//	            new UrlBasedCorsConfigurationSource();
//
//	    source.registerCorsConfiguration("/**", configuration);
//
//	    return source;
//	}

	
}
