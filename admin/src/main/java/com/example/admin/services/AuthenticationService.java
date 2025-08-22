package com.example.admin.services;

import com.example.admin.dto.internal.AdminDetail;
import com.example.admin.dto.internal.AdminJwtPayload;
import com.example.admin.dto.req.LoginRequest;
import com.example.admin.dto.req.SignupRequest;
import com.example.repository.AdminRepository;
import com.example.dto.internal.BaseApiResponse;
import com.example.entities.Admin;
import com.example.services.CookieService;
import com.example.services.JwtService;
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
public class AuthenticationService {
    private final CookieService cookieService;
    private final JwtService jwtService;
    private final AdminRepository adminRepository;
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Value("${auth.cookie.name}")
    private String authCookie;

    public BaseApiResponse signup(SignupRequest signupRequest){

        if(adminRepository.existsByEmail(signupRequest.getEmail())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "email is already taken");

        }

        String hashedPassword = encoder.encode(signupRequest.getPassword());
        Admin admin = new Admin(signupRequest.getName(), signupRequest.getEmail(), hashedPassword);

        adminRepository.save(admin);
        return new BaseApiResponse("Admin created successfully");
    }

    public String generateLoginToken(LoginRequest loginRequest) {
        try {
            Supplier<RuntimeException> adminNotFoundHandler = () -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No user found for this email");

            Admin admin = adminRepository.findByEmail(loginRequest.getEmail()).orElseThrow(adminNotFoundHandler);

            if (!encoder.matches(loginRequest.getPassword(), admin.getPassword())) {
                log.error("Password did not match for email: {}", loginRequest.getEmail());
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Password did not match");
            }

            log.info("Login successful for email: {}", loginRequest.getEmail());
            AdminJwtPayload adminJwtPayload = new AdminJwtPayload(
                    admin.getId()
            );

            return jwtService.createJwtToken(adminJwtPayload);
        } catch (ResponseStatusException e) {
            log.error("Login failed for username: {}", loginRequest.getEmail(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during login process for username: {}", loginRequest.getEmail(), e);
            throw new RuntimeException("Unexpected error during login process", e);
        }
    }


    public void login(LoginRequest loginRequest, HttpServletResponse response) {
        String token = generateLoginToken(loginRequest);
        cookieService.setCookie(response, authCookie, token);
    }


    public AdminJwtPayload authenticateRequest(HttpServletRequest request) {
        try {
            String token = cookieService.getCookieValueOrThrow(request, authCookie);
            if(token == null || token.isEmpty()){
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No authentication token provided");
            }
            return jwtService.getJwtPayload(token, AdminJwtPayload.class);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, e.getMessage());
        }
    }


    public AdminDetail getAuthenticatedAdmin(HttpServletRequest request) {
        AdminJwtPayload payload = authenticateRequest(request);
        Admin admin = adminRepository.findById(payload.getAdminId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin not found"));
        return new AdminDetail(admin.getId(), admin.getName());
    }

    public BaseApiResponse resetPassword(HttpServletRequest request, String newPassword){
       AdminJwtPayload adminJwtPayload = authenticateRequest(request);
       Admin admin = adminRepository.findById(adminJwtPayload.getAdminId()).orElseThrow(
               () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin not found"));

       String hashedPassword = encoder.encode(newPassword);
       admin.setPassword(hashedPassword);
       return new BaseApiResponse("new password set successfully");
    }

    
}
