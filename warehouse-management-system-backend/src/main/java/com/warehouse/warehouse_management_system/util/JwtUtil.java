package com.warehouse.warehouse_management_system.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT (JSON Web Token) utility component for the warehouse management system.
 *
 * <p>Provides token generation, validation, and claim extraction backed by
 * HMAC-SHA keys. Works alongside the existing
 * {@link com.warehouse.warehouse_management_system.security.JwtTokenProvider}
 * to give service-layer code a rich, domain-oriented JWT API.</p>
 *
 * <p>Configuration properties required in {@code application.properties} /
 * {@code application.yml}:</p>
 * <pre>
 * jwt.secret=&lt;min-32-character-secret-key&gt;
 * jwt.expiration-ms=86400000
 * jwt.refresh-expiration-ms=604800000
 * </pre>
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    // -------------------------------------------------------------------------
    // Injected properties
    // -------------------------------------------------------------------------

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    @Value("${jwt.refresh-expiration-ms:604800000}")
    private long refreshExpirationMs;

    // -------------------------------------------------------------------------
    // Custom claim keys
    // -------------------------------------------------------------------------

    private static final String CLAIM_ROLES      = "roles";
    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String TOKEN_TYPE_ACCESS  = "ACCESS";
    private static final String TOKEN_TYPE_REFRESH = "REFRESH";

    // =========================================================================
    // Signing Key
    // =========================================================================

    /**
     * Builds a {@link SecretKey} from the configured secret string.
     * The secret must be at least 32 characters long for HMAC-SHA256.
     *
     * @return {@link SecretKey} for signing / verification
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // =========================================================================
    // Token Generation
    // =========================================================================

    /**
     * Generates an access token for the given {@link UserDetails}.
     * The token contains the username as subject, roles claim, and expiry.
     *
     * @param userDetails Spring Security UserDetails principal
     * @return signed JWT string
     */
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        java.util.List<String> roles = userDetails.getAuthorities().stream()
                .map(org.springframework.security.core.GrantedAuthority::getAuthority)
                .collect(java.util.stream.Collectors.toList());
        claims.put(CLAIM_ROLES, roles);
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_ACCESS);
        return buildToken(claims, userDetails.getUsername(), jwtExpirationMs);
    }

    /**
     * Generates an access token for a bare username string (no roles).
     *
     * @param username the subject of the token
     * @return signed JWT string
     */
    public String generateAccessToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_ACCESS);
        return buildToken(claims, username, jwtExpirationMs);
    }

    /**
     * Generates a refresh token for the given {@link UserDetails}.
     * Refresh tokens have a longer lifespan and carry a distinct type claim.
     *
     * @param userDetails Spring Security UserDetails principal
     * @return signed JWT refresh token string
     */
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_REFRESH);
        return buildToken(claims, userDetails.getUsername(), refreshExpirationMs);
    }

    /**
     * Generates a refresh token for a bare username string.
     *
     * @param username the subject of the token
     * @return signed JWT refresh token string
     */
    public String generateRefreshToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_REFRESH);
        return buildToken(claims, username, refreshExpirationMs);
    }

    /**
     * Generates an access token with additional custom claims.
     *
     * @param extraClaims additional claims to embed (must not override reserved keys)
     * @param userDetails Spring Security UserDetails principal
     * @return signed JWT string
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>(extraClaims);
        java.util.List<String> roles = userDetails.getAuthorities().stream()
                .map(org.springframework.security.core.GrantedAuthority::getAuthority)
                .collect(java.util.stream.Collectors.toList());
        claims.put(CLAIM_ROLES, roles);
        claims.put(CLAIM_TOKEN_TYPE, TOKEN_TYPE_ACCESS);
        return buildToken(claims, userDetails.getUsername(), jwtExpirationMs);
    }

    // -------------------------------------------------------------------------
    // Internal builder
    // -------------------------------------------------------------------------

    private String buildToken(Map<String, Object> claims,
                              String subject,
                              long expirationMs) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    // =========================================================================
    // Claim Extraction
    // =========================================================================

    /**
     * Extracts the subject (username) from a JWT token.
     *
     * @param token JWT string
     * @return the subject claim value
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the expiration date from a JWT token.
     *
     * @param token JWT string
     * @return expiration {@link Date}
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extracts the issued-at date from a JWT token.
     *
     * @param token JWT string
     * @return issued-at {@link Date}
     */
    public Date extractIssuedAt(String token) {
        return extractClaim(token, Claims::getIssuedAt);
    }

    /**
     * Extracts the token type claim ({@code "ACCESS"} or {@code "REFRESH"}).
     *
     * @param token JWT string
     * @return token type string, or {@code null} if absent
     */
    public String extractTokenType(String token) {
        return extractClaim(token, claims -> claims.get(CLAIM_TOKEN_TYPE, String.class));
    }

    /**
     * Generic claim extractor using a resolver function.
     *
     * @param token          JWT string
     * @param claimsResolver function to extract the desired claim
     * @param <T>            return type
     * @return extracted claim value
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parses and returns all claims from the given token.
     *
     * @param token JWT string
     * @return {@link Claims} payload
     * @throws JwtException if the token is invalid or cannot be parsed
     */
    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // =========================================================================
    // Token Validation
    // =========================================================================

    /**
     * Validates a JWT token against a {@link UserDetails} principal.
     * Checks both signature validity and that the username matches.
     *
     * @param token       JWT string
     * @param userDetails Spring Security UserDetails principal
     * @return {@code true} if the token is valid for the given user
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token);
            return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Validates a JWT token by verifying its signature only (no UserDetails check).
     *
     * @param token JWT string
     * @return {@code true} if the token has a valid signature and is not expired
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token is unsupported: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT token is malformed: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("JWT signature is invalid: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT token is empty or null: {}", e.getMessage());
        }
        return false;
    }

    /**
     * Checks whether a token is an access token (not a refresh token).
     *
     * @param token JWT string
     * @return {@code true} if the token type claim is {@code "ACCESS"}
     */
    public boolean isAccessToken(String token) {
        try {
            return TOKEN_TYPE_ACCESS.equals(extractTokenType(token));
        } catch (JwtException e) {
            return false;
        }
    }

    /**
     * Checks whether a token is a refresh token.
     *
     * @param token JWT string
     * @return {@code true} if the token type claim is {@code "REFRESH"}
     */
    public boolean isRefreshToken(String token) {
        try {
            return TOKEN_TYPE_REFRESH.equals(extractTokenType(token));
        } catch (JwtException e) {
            return false;
        }
    }

    // =========================================================================
    // Token Metadata
    // =========================================================================

    /**
     * Returns the configured access token expiration in milliseconds.
     *
     * @return access token expiration time in ms
     */
    public long getExpirationMs() {
        return jwtExpirationMs;
    }

    /**
     * Returns the configured refresh token expiration in milliseconds.
     *
     * @return refresh token expiration time in ms
     */
    public long getRefreshExpirationMs() {
        return refreshExpirationMs;
    }

    /**
     * Returns the remaining validity duration for a token in milliseconds.
     * Returns {@code 0} if the token is already expired.
     *
     * @param token JWT string
     * @return remaining validity in ms
     */
    public long getRemainingValidityMs(String token) {
        try {
            Date expiration = extractExpiration(token);
            long remaining = expiration.getTime() - System.currentTimeMillis();
            return Math.max(remaining, 0L);
        } catch (JwtException e) {
            return 0L;
        }
    }

    // =========================================================================
    // Private helpers
    // =========================================================================

    /**
     * Determines if a token's expiration date has passed.
     *
     * @param token JWT string
     * @return {@code true} if the token is expired
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}
