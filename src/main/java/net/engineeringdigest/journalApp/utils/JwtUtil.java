package net.engineeringdigest.journalApp.utils;

import lombok.extern.slf4j.Slf4j;
import net.engineeringdigest.journalApp.enums.AuthProviderType;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class JwtUtil {

  private String SECRET_KEY = "TaK+HaV^uvCHEFsEVfypW#7g9^k*Z8$V";

  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
  }

  public String extractUsername(String token) {
    Claims claims = extractAllClaims(token);
    return claims.getSubject();
  }

  public Date extractExpiration(String token) {
    return extractAllClaims(token).getExpiration();
  }

  private Claims extractAllClaims(String token) {
    return Jwts.parser()
        .verifyWith(getSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private Boolean isTokenExpired(String token) {
    return extractExpiration(token).before(new Date());
  }

  public String generateToken(String username) {
    Map<String, Object> claims = new HashMap<>();
    return createToken(claims, username);
  }

  private String createToken(Map<String, Object> claims, String subject) {
    return Jwts.builder()
        .claims(claims)
        .subject(subject)
        .header().empty().add("typ","JWT")
        .and()
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 5 minutes expiration time
        .signWith(getSigningKey())
        .compact();
  }

  public Boolean validateToken(String token) {
    return !isTokenExpired(token);
  }

  public AuthProviderType getProviderTypeFromRegistraitonId(String registrationId) {
    return switch(registrationId.toLowerCase()){
      case "google" -> AuthProviderType.GOOGLE;
      case "github" -> AuthProviderType.GITHUB;
      case "facebook" -> AuthProviderType.FACEBOOK;
      case "email" -> AuthProviderType.EMAIL;
      case "twitter" -> AuthProviderType.TWITTER;
      default -> throw new IllegalArgumentException("Unsupported OAuth2 provider: " + registrationId);
    };
  }


  public String determineProviderIdFromOAuth2User(OAuth2User oAuth2User, String registrationId) {
    String providerId = switch(registrationId.toLowerCase()){
      case "google" -> oAuth2User.getAttributes().get("sub").toString();
      case "github" -> oAuth2User.getAttributes().get("id").toString();
      default -> {
        log.error("Unsupported OAuth2 provider: " + registrationId);
        throw new IllegalArgumentException("Unsupported OAuth2 provider: " + registrationId);
      }
    };
    if(providerId == null) {
      log.error("Unsupported OAuth2 provider: " + registrationId);
      throw new IllegalArgumentException("Unsupported OAuth2 provider: " + registrationId);
    }
    return providerId;
  }

  public String determinUserNameFromOAuth2User(OAuth2User oAuth2User,String registrationId, String providerId){
    String email =  oAuth2User.getAttributes().get("email").toString();
    if(email !=null && !email.isBlank()){
      return email;
    }
    return switch ( registrationId.toLowerCase()){
      case "google" -> oAuth2User.getAttributes().get("sub").toString();
      case "github" -> oAuth2User.getAttributes().get("login").toString();
      default -> providerId;
    };
  }

}

