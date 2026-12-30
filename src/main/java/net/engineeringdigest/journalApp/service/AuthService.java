package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.entity.AuthResponseEntity;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.enums.AuthProviderType;
import net.engineeringdigest.journalApp.repository.UserRepository;
import net.engineeringdigest.journalApp.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

  @Autowired
  private JwtUtil jwtUtil;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private UserService userService;

  public ResponseEntity<AuthResponseEntity> handleOAuth2LoginRequest(OAuth2User oAuth2User, String registrationId) {

    AuthProviderType providerType = jwtUtil.getProviderTypeFromRegistraitonId(registrationId);
    String providerId = jwtUtil.determineProviderIdFromOAuth2User(oAuth2User, registrationId);

    User user = userRepository.findByProviderIdAndProviderType(providerId, providerType);
    String email = oAuth2User.getAttribute("email");

    User emailUser = userRepository.findByEmail(email);

    if (user == null && emailUser == null) {

      String username = jwtUtil.determinUserNameFromOAuth2User(
          oAuth2User,
          registrationId,
          providerId
      );

      User newUser = User.builder()
          .username(username)
          .email(email)
          .providerId(providerId)
          .providerType(providerType)
          .password(null)
          .build();

      userService.saveOAuth2User(newUser);

      user = newUser;
    }else if(user !=null){
      if(email!= null && !email.isBlank() && !email.equals(user.getEmail())){
        user.setEmail(email);
        userRepository.save(user);
      }
    }else{
      throw new BadCredentialsException("Email already registered with provider:" + emailUser.getProviderType());
    }
    String jwt = jwtUtil.generateToken(user.getUsername());

    return ResponseEntity.ok(
        new AuthResponseEntity(
            jwt,
            user.getUsername(),
            user.getEmail()
        )
    );


    //fetch provider type and provider id
    // save provider type and provider id info in user

    // if user have account then login directly
    // otherwise, first signup and then login
  }
}
