package com.example.controller;

import com.example.services.BlogCategoryLinkService;
import com.example.services.JwtService;
import com.nimbusds.jwt.proc.BadJWTException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Log4j2
@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestingController {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    private static class JwtTestPayload {
        private String userName;
        private String password;
    }

    private final JwtService jwtService;
    private final BlogCategoryLinkService blogCategoryLinkService;

    @GetMapping("/gen-jwt")
    public ResponseEntity<String> genJwt() {
        JwtTestPayload jwtTestPayload = new JwtTestPayload(
                "userName",
                "password"
        );
        final String jwt = jwtService.createJwtToken(jwtTestPayload);
        return ResponseEntity.ok(jwt);
    }

    @GetMapping("/parse-jwt")
    public ResponseEntity<Object> parseJwt() {
        final String jwt = "eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE3MzkzNjg0NDYsInBheWxvYWQiOiJ7XCJ1c2VyTmFtZVwiOlwidXNlck5hbWVcIixcInBhc3N3b3JkXCI6XCJwYXNzd29yZFwifSJ9.l3VXJL2kDSghUgEB_ZKDu3k0C4ehixCiWOfZRGn4INA";

        JwtTestPayload jwtTestPayload = null;
        try {
            jwtTestPayload = jwtService.getJwtPayload(jwt, JwtTestPayload.class);
        } catch (BadJWTException e) {
            throw new RuntimeException(e);
        }
        return ResponseEntity.ok(jwtTestPayload);
    }

    private static final String UPLOAD_DIR = "uploads/";

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            File directory = new File(UPLOAD_DIR);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            Path path = Paths.get(UPLOAD_DIR + file.getOriginalFilename());
            Files.write(path, file.getBytes());
            return ResponseEntity.ok("File uploaded successfully: " + file.getOriginalFilename());
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("File upload failed.");
        }
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String fileName) {
        try {
            Path path = Paths.get(UPLOAD_DIR + fileName);
            byte[] fileBytes = Files.readAllBytes(path);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(fileBytes);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }


    @PostMapping("/register/blog-category/{id}")
    public ResponseEntity<?> registerBlogInCategories(String id, @RequestBody List<String> categoryIds){
        return ResponseEntity.ok(blogCategoryLinkService.registerBlogInCategories(id, categoryIds));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteByBlogId(String id){
        blogCategoryLinkService.deleteByBlogId(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/deleteByCategory/{id}")
    public ResponseEntity<?> deleteByCategoryId(String id){
        blogCategoryLinkService.deleteByCategoryId(id);
        return ResponseEntity.ok().build();
    }

}
