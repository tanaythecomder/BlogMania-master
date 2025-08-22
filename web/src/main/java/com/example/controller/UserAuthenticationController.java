package com.example.controller;

import com.example.dto.req.LoginRequest;
import com.example.dto.req.SignupRequest;
import com.example.dto.req.UpdateUserProfile;
import com.example.services.UserAuthenticationService;
import com.example.services.UsersService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
@RequestMapping("/user")
public class UserAuthenticationController {
    private final UserAuthenticationService userAuthenticationService;
    private final UsersService usersService;


    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest){
        return ResponseEntity.ok(userAuthenticationService.signup(signupRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletResponse response){
        userAuthenticationService.login(loginRequest, response);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/get-by-request")
    public ResponseEntity<?> getUser(HttpServletRequest request){
        return ResponseEntity.ok(userAuthenticationService.getUser(request));
    }

    @GetMapping
    public ResponseEntity<?> getAll(){
        return  ResponseEntity.ok(usersService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable String id){
        return ResponseEntity.ok(usersService.getUserDetailsById(id));
    }

    // not working
    @GetMapping("/like-blog/{id}")
    public ResponseEntity<?> getLikedBlogsOfUser(@PathVariable String id){
        return ResponseEntity.ok(usersService.getLikedBlogsOfUser(id));
    }

    @GetMapping("/comment-detail/{id}")
    public ResponseEntity<?> getCommentsOfUser(@PathVariable String id){
        return ResponseEntity.ok(usersService.getCommentsOfUser(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUserProfileDetails(@PathVariable String id, @RequestBody UpdateUserProfile updateUserProfile){
        return ResponseEntity.ok(usersService.updateUserProfileDetails(id, updateUserProfile));
    }

    @GetMapping("/profile-detail/{id}")
    public ResponseEntity<?> getUserDetails(@PathVariable String id){
        return ResponseEntity.ok(usersService.getUserDetails(id));
    }
}
