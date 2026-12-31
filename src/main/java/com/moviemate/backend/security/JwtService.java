package com.moviemate.backend.security;

import com.moviemate.backend.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final JwtParser jwtParser;
    private final long jwtExpirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secretKey,
            @Value("${app.jwt.expiration-ms}") long jwtExpirationMs
    ) {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        // JwtParser của JJWT là immutable & thread-safe, khởi tạo 1 lần duy nhất thay vì build lại mỗi request.
        this.jwtParser = Jwts.parser()
                .verifyWith(this.signingKey)
                .build();
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public String generateToken(User user, List<String> roleCodes) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtExpirationMs);
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getUserId())
                .claim("roles", roleCodes)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Parse và xác thực chữ ký + hạn sử dụng (exp) đúng 1 lần duy nhất.
     * Nếu token sai chữ ký, sai định dạng hoặc đã hết hạn, JJWT sẽ tự ném JwtException / ExpiredJwtException.
     */
    public Claims parseClaims(String token) {
        return jwtParser.parseSignedClaims(token).getPayload();
    }
}
