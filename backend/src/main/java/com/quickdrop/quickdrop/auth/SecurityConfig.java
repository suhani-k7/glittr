package com.quickdrop.quickdrop.auth;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http,
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) throws Exception {
		// Security errors happen before any controller runs, so pass them on to
		// GlobalExceptionHandler to get the same JSON format as every other error.
		AuthenticationEntryPoint notLoggedIn = (request, response, e) -> errors.resolveException(request, response, null, e);
		AccessDeniedHandler forbidden = (request, response, e) -> errors.resolveException(request, response, null, e);

		return http
				// CSRF attacks rely on cookies. We use an Authorization header instead.
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/api/auth/**", "/actuator/health", "/error").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/stores/**").permitAll()
						.requestMatchers("/api/admin/**").hasRole("ADMIN")
						.requestMatchers("/api/staff/**").hasRole("STORE_STAFF")
						.requestMatchers("/api/rider/**").hasRole("RIDER")
						.requestMatchers(HttpMethod.POST, "/api/orders").hasRole("CUSTOMER")
						.requestMatchers(HttpMethod.GET, "/api/orders").hasRole("CUSTOMER")
						.requestMatchers(HttpMethod.POST, "/api/orders/*/cancel")
						.hasAnyRole("CUSTOMER", "STORE_STAFF", "ADMIN")
						// Which orders each user may see or cancel is checked in OrderService.
						.anyRequest().authenticated())
				.oauth2ResourceServer(oauth2 -> oauth2
						.jwt(jwt -> jwt.jwtAuthenticationConverter(roleFromToken()))
						.authenticationEntryPoint(notLoggedIn)
						.accessDeniedHandler(forbidden))
				.exceptionHandling(e -> e.authenticationEntryPoint(notLoggedIn).accessDeniedHandler(forbidden))
				.build();
	}

	/** Reads the token's "role" claim, so role ADMIN becomes the authority ROLE_ADMIN. */
	private JwtAuthenticationConverter roleFromToken() {
		JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
		authorities.setAuthoritiesClaimName("role");
		authorities.setAuthorityPrefix("ROLE_");
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(authorities);
		return converter;
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	JwtEncoder jwtEncoder(JwtProperties properties) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(properties.key()));
	}

	@Bean
	JwtDecoder jwtDecoder(JwtProperties properties) {
		return NimbusJwtDecoder.withSecretKey(properties.key()).macAlgorithm(MacAlgorithm.HS256).build();
	}
}
