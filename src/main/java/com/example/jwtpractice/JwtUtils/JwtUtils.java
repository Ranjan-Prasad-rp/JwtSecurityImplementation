package com.example.jwtpractice.JwtUtils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtUtils {
    private static final String SECRET_KEY = "hiI7Gu0JzZiDBRZU9veTsgV4p8OPKXx6MyHQAEqrqxu8cN20m92Pur30WOlW6v27lFyshpTcymsVTb1jg6banoIGTsrfWohrhHqESIULVmf8Kd2axBJ8DVOZlg2ObshLebIBxVaTV9tc1jpvKKPTjman472wBHOktJW0IJMnGMve2vQYuKUKyQZmdzP2pYn8DpFxUQ3jLGvh7U5CV27n1u7osfEOtombrKueeWRIqSoXFjXzQ7cUPw4xlhCbUngU"; // Use a secure key in production

    // 1.Implement JWT utility methods here (e.g., generateToken, validateToken, extractUsername, etc.)
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }



    // 3.custom extractor method to extract any claim from the token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }


    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }


    public String generateToken(Map<String, Object> extraclaims,UserDetails userDetails) {
        return Jwts.builder()
                .setClaims(extraclaims)
                .setSubject(userDetails.getUsername())
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 24)) // Token valid for 24 minutes
                .compact();
    }



    //2. extracting all claims from the token
    public Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey()) // Use a secure key in production
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private  Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private Key getSignInKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    }

}

