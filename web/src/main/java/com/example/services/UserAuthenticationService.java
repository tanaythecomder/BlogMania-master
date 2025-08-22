package com.example.services;

import com.example.dto.internal.BaseApiResponse;
import com.example.dto.internal.UserDetail;
import com.example.dto.internal.UserJwtPayload;
import com.example.dto.req.LoginRequest;
import com.example.dto.req.SignupRequest;
import com.example.entities.Users;
import com.example.exceptions.CookieNotFoundException;
import com.example.exceptions.JwtException;
import com.example.repository.UserRepository;
import com.nimbusds.jwt.proc.BadJWTException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Log4j2
public class UserAuthenticationService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final CookieService cookieService;
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Value("${user.auth.cookie.name}")
    private String authCookie;

    public BaseApiResponse signup(SignupRequest signupRequest){
        String email = signupRequest.getEmail();
        if(userRepository.existsByEmail(email)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "this email is already exists");
        }
        String hashedPassword = encoder.encode(signupRequest.getPassword());
        Users user = new Users(
                signupRequest.getName(),
                signupRequest.getGender(),
                signupRequest.getAbout(),
                signupRequest.getEmail(),
                hashedPassword,
                null,
                null,
                null
        );

        userRepository.save(user);
        return new BaseApiResponse("user created successfully");
    }

    public void login(LoginRequest loginRequest, HttpServletResponse response){
        try {
            String email = loginRequest.getEmail();
            Supplier<RuntimeException> userNotFoundHandler = () ->
                    new ResponseStatusException(HttpStatus.FORBIDDEN, "password does not match");

            Users user = userRepository.findByEmail(email)
                   .orElseThrow(userNotFoundHandler);

            if(!encoder.matches(loginRequest.getPassword(), user.getPassword())){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "password does not match");
            }


            UserJwtPayload userJwtPayload = new UserJwtPayload(
                    user.getId()
            );

            String token = jwtService.createJwtToken(userJwtPayload);
            cookieService.setCookie(response, authCookie,token);
        } catch (ResponseStatusException e) {
            log.error("Login failed for email: {}", loginRequest.getEmail(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during login process for email: {}", loginRequest.getEmail(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Unexpected error during login process");
        }
    }

    public UserJwtPayload getUserJwtPayload(HttpServletRequest request){
        try {
            String token = cookieService.getCookieValueOrThrow(request, authCookie);
            System.out.println(token);
            if(token == null || token.isEmpty()){
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "token is null");
            }
            return jwtService.getJwtPayload(token, UserJwtPayload.class);

        }
        catch(CookieNotFoundException | BadJWTException | JwtException e) {
            log.error("user is unauthorized", e);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }

    public UserDetail getUser(HttpServletRequest request){
        UserJwtPayload userJwtPayload =  getUserJwtPayload(request);
        Users user = userRepository.findById(userJwtPayload.getId()).orElse(null);
        if(user == null){
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found");
        }
        return new UserDetail(user.getEmail(),user.getName(), user.getGender());
    }
}
