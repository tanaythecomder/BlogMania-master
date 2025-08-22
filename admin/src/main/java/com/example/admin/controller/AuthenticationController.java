package com.example.admin.controller;


import com.example.admin.dto.internal.AdminDetail;
import com.example.admin.dto.req.LoginRequest;
import com.example.admin.dto.req.SignupRequest;
import com.example.admin.services.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")

public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest){
        return ResponseEntity.ok(authenticationService.signup(signupRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response){
        authenticationService.login(loginRequest, response);
        return ResponseEntity.ok().build();
    }

    // admin-details
    @GetMapping
    public ResponseEntity<AdminDetail> getAdminDetail(HttpServletRequest request){
        return ResponseEntity.ok(authenticationService.getAuthenticatedAdmin(request));
    }
}
