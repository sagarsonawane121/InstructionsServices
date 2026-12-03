package com.bank.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import java.nio.charset.StandardCharsets;
@Configuration
public class GatewaySecurity {
 @Bean SecurityWebFilterChain chain(ServerHttpSecurity http) {
  return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
   .authorizeExchange(ex -> ex
    .pathMatchers("/api/auth/**", "/actuator/health/**").permitAll()
    .anyExchange().authenticated())
   .oauth2ResourceServer(o -> o.jwt(jwt -> {})).build();
 }
 @Bean ReactiveJwtDecoder jwtDecoder(@Value("${app.jwt.secret}") String secret) {
  return NimbusReactiveJwtDecoder.withSecretKey(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256")).build();
 }
}
