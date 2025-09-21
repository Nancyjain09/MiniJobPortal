package com.lms.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import static org.springframework.security.config.Customizer.withDefaults;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtAuthFilter;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable()).cors(withDefaults()) // ✅ Enable CORS with default config
//            .authorizeHttpRequests(auth -> auth
//                .requestMatchers("/api/auth/**").permitAll()
//                .requestMatchers(HttpMethod.POST, "/api/books/**").hasAuthority("LIBRARIAN")
//                .requestMatchers(HttpMethod.PUT, "/api/books/**").hasAuthority("LIBRARIAN")
//                .requestMatchers(HttpMethod.DELETE, "/api/books/**").hasAuthority("LIBRARIAN")
//                .requestMatchers("/api/borrow/**").hasAuthority("MEMBER")
//                .anyRequest().authenticated())

				.authorizeHttpRequests(auth -> auth
						// Public endpoints (anyone can access)
						.requestMatchers("/api/auth/**").permitAll().requestMatchers(HttpMethod.GET, "/api/jobs/**")
						.permitAll() // job board is public

						// Admin-only endpoints
						.requestMatchers(HttpMethod.POST, "/api/jobs/**").hasAuthority("ADMIN")
						.requestMatchers(HttpMethod.PUT, "/api/jobs/**").hasAuthority("ADMIN")
						.requestMatchers(HttpMethod.DELETE, "/api/jobs/**").hasAuthority("ADMIN")
						.requestMatchers("/api/applications/job/**").hasAuthority("ADMIN") // view all applications for
																							// a job

						// Seeker-only endpoints
						.requestMatchers("/api/applications/**").hasAuthority("SEEKER") // apply, withdraw,
																						// myApplications

						// Generic user info (accessible to both roles once authenticated)
						.requestMatchers("/api/users/**").authenticated()

						// Anything else requires authentication
						.anyRequest().authenticated())

				.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(List.of("http://localhost:5174")); // Vue frontend
		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("*"));
		configuration.setAllowCredentials(true); // Required if sending Authorization header

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	// ✅ Add AuthenticationManager bean so AuthService can inject it
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
}
