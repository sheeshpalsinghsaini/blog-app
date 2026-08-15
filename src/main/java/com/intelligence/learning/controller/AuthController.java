package com.intelligence.learning.controller;


import com.intelligence.learning.entity.UserEntity;
import com.intelligence.learning.mapper.UserMapper;
import com.intelligence.learning.model.dto.LoginRequest;
import com.intelligence.learning.model.dto.TokenResponse;
import com.intelligence.learning.repository.UserRepository;
import com.intelligence.learning.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Mapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/jwt_auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserMapper mapper;
    private final JwtService jwtService;


    @PostMapping("/login")
    public ResponseEntity<TokenResponse> generateToken(@RequestBody LoginRequest loginRequest){

        // authenticate entered emailId
        try {

            // fetch user form DB
            // Database user password compare with loginRequest password
            // OR we can use AuthenticationManager

            UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword());
            Authentication authenticate = authenticationManager.authenticate(usernamePasswordAuthenticationToken);

            // if user is not authenticated, will return 401 Unauthorized
            if(!authenticate.isAuthenticated()){
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // if user is authenticated then will return response with JWT token

            UserEntity userEntity = userRepository.findByEmailId(loginRequest.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with username: "
                            + loginRequest.getUsername()));

            TokenResponse tokenResponse = TokenResponse.builder()
                    .accessToken(jwtService.generateAccessToken(userEntity))
                    .refreshToken(jwtService.generateRefreshToken(userEntity))
                    .user(mapper.toDTO(userEntity))
                    .build();

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(tokenResponse);


        }catch (AuthenticationException exception){
            log.error("Authentication Exception: {}", exception.getMessage());
            throw new BadCredentialsException("Invalid username or password");
        }
    }

}
