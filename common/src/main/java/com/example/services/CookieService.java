package com.example.services;

import com.example.exceptions.CookieNotFoundException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;
import java.util.Optional;

@Service
public class CookieService {

    // set the cookie with the name and value in the response
    public void setCookie(HttpServletResponse response, String name, String value) {
        Cookie cookie = new Cookie(name, value);
        cookie.setPath("/");
        cookie.setMaxAge(36000);
        response.addCookie(cookie);
    }

    public void setCookie(HttpServletResponse response, Cookie cookie) {}

    // get the first cookie with the name
    // if the cookie is not existing then return empty optional
    public Optional<String> getCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if(cookies == null){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"cookie is not found");
        }
        for(Cookie cookie : cookies){
            if(Objects.equals(cookie.getName(), name)){
                return Optional.of(cookie.getValue());
            }
        }
        return Optional.empty();
    }

    // same as above but if cookie is not existing then throw CookieNotFoundException ( create it as well )
    public String getCookieValueOrThrow(HttpServletRequest request, String name) {
        Optional<String> cookieOptional = getCookie(request,name);
        if(cookieOptional.isEmpty()){
            throw new CookieNotFoundException("Cookie with name" + name +" not found");
        }
        return cookieOptional.get();
    }

}
