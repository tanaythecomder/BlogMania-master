package com.example.services;

import com.example.exceptions.JwtException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.BadJWTException;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Log4j2
@Service
@RequiredArgsConstructor
public class JwtService {
    private final ObjectMapper objectMapper;

    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${jwt.expiration-time}")
    private long expirationTime;

    public <T> String createJwtToken(T payload) {
        try{
            String jsonPayload = objectMapper.writeValueAsString(payload);

            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                    .claim("payload", jsonPayload)
                    .expirationTime(new Date(System.currentTimeMillis() + expirationTime))
                    .build();

            JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);

            SignedJWT signedJWT = new SignedJWT(header, claimsSet);

            JWSSigner signer = new MACSigner(SECRET);

            signedJWT.sign(signer);

            return signedJWT.serialize();
        }
        catch(Exception e){
            log.error("[JWT SERVICE] Failed to create jwt for payload {} with error {}", payload, e);
            throw new JwtException("Failed to create JWT");
        }
    }


    public <T> T getJwtPayload(String token, Class<T> clazz) throws JwtException, BadJWTException {
        try{
            System.out.println("Token to be parsed: " + token);
            SignedJWT signedJWT = SignedJWT.parse(token);

            System.out.println(signedJWT);
            JWSVerifier verifier = new MACVerifier(SECRET);
            if (!signedJWT.verify(verifier)) {
                throw new BadJWTException("Invalid JWT signature");
            }

            if (signedJWT.getJWTClaimsSet().getExpirationTime().before(new Date())) {
                throw new BadJWTException("JWT token has expired");
            }

            String payloadJson = signedJWT.getJWTClaimsSet().getStringClaim("payload");
            if (payloadJson == null) {
                throw new JwtException("Payload claim not found in JWT");
            }
            return objectMapper.readValue(payloadJson, clazz);
        }
        catch (Exception e) {
            log.error("[JWT SERVICE] Failed to parse JWT token {}", token, e);
            throw new JwtException("Failed to parse jwt token : " + e.getMessage(), e);
        }
    }
}
