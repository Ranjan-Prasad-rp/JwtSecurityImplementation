package com.example.jwtpractice.Service;

import com.example.jwtpractice.Controller.AuthenticationResponse;
import com.example.jwtpractice.Controller.LoginRequest;
import com.example.jwtpractice.Controller.RegisterRequest;
import com.example.jwtpractice.Entity.Role;
import com.example.jwtpractice.Entity.UserJwt;
import com.example.jwtpractice.JwtAuth.JwtAuthentication;
import com.example.jwtpractice.JwtUtils.JwtUtils;
import com.example.jwtpractice.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private  final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    private Logger logger = LoggerFactory.getLogger(JwtAuthentication.class);

    public AuthenticationResponse register(RegisterRequest request) {
        logger.info("Registering user with email: {}", request.getEmail());
        if(userRepo.findByEmail(request.getEmail()).isPresent()){
            return AuthenticationResponse.builder()
                    .token("User Already Exists")
                    .build();
        }
        var   user = UserJwt.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();
        userRepo.save(user);
        var jwtToken = jwtUtils.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();


    }

    public AuthenticationResponse authentiate(LoginRequest request) {
      authenticationManager.authenticate(
              new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
              )
      );
      var user = userRepo.findByEmail(request.getEmail()).orElseThrow();
        var jwtToken = jwtUtils.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();

    }
}
