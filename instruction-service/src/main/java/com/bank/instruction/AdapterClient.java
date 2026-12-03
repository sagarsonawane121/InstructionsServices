package com.bank.instruction;

import org.springframework.stereotype.Component;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.client.RestClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
@Component
public class AdapterClient {
 private final RestClient client;
 public AdapterClient(RestClient.Builder builder){client=builder.baseUrl("http://instruction-adapter-service")
 .requestInterceptor((request,body,execution)->{
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth instanceof JwtAuthenticationToken token){request.getHeaders().setBearerAuth(token.getToken().getTokenValue());}
  return execution.execute(request,body);
 }).build();}
 @CircuitBreaker(name="adapter",fallbackMethod="fallback")
 public String process(long id){return client.post().uri("/api/adapter/process/{id}",id).retrieve().body(String.class);}
 public String fallback(long id,Throwable ex){return "Adapter temporarily unavailable; retry instruction "+id;}
}
@Configuration class ClientConfiguration {
 @Bean @LoadBalanced RestClient.Builder loadBalancedRestClientBuilder(){return RestClient.builder();}
}
