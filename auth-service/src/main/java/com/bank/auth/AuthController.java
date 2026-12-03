package com.bank.auth;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users;
 private final PasswordEncoder passwords;
 private final JwtEncoder jwt;
 public AuthController(UserRepository users,PasswordEncoder passwords,JwtEncoder jwt){this.users=users;this.passwords=passwords;this.jwt=jwt;}
 public record Credentials(@NotBlank String username,@NotBlank String password){}
 public record TokenResponse(String accessToken,String tokenType,long expiresIn){}
 @PostMapping("/register")
 public ResponseEntity<?> register(@Valid @RequestBody Credentials c){
  if(users.findByUsername(c.username()).isPresent())return ResponseEntity.status(409).body("Username already exists");
  users.save(new AppUser(c.username(),passwords.encode(c.password()),"USER"));
  return ResponseEntity.status(HttpStatus.CREATED).body("Registered");
 }
 @PostMapping("/login")
 public ResponseEntity<?> login(@Valid @RequestBody Credentials c){
  var user=users.findByUsername(c.username());
  if(user.isEmpty() || !passwords.matches(c.password(),user.get().getPasswordHash())) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
  Instant now=Instant.now();
  var claims=JwtClaimsSet.builder().issuer("bank-instruction-demo").subject(c.username())
    .issuedAt(now).expiresAt(now.plus(30,ChronoUnit.MINUTES)).claim("roles",java.util.List.of(user.get().getRole())).build();
  var token=jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
  return ResponseEntity.ok(new TokenResponse(token,"Bearer",1800));
 }
}
