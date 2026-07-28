package com.cenfotec.crudbackend.logic.entity.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${security.jwt.secret}")
    private String claveSecreta;

    @Value("${security.jwt.expiration}")
    private long tiempoExpiracion;

    public String generarToken(UserDetails usuario) {
        Map<String, Object> claims = new HashMap<>();

        claims.put(
                "roles",
                usuario.getAuthorities()
                        .stream()
                        .map(authority -> authority.getAuthority())
                        .toList()
        );

        return construirToken(claims, usuario);
    }

    private String construirToken(
            Map<String, Object> claims,
            UserDetails usuario
    ) {
        Date fechaActual = new Date();
        Date fechaExpiracion = new Date(
                fechaActual.getTime() + tiempoExpiracion
        );

        return Jwts.builder()
                .claims(claims)
                .subject(usuario.getUsername())
                .issuedAt(fechaActual)
                .expiration(fechaExpiracion)
                .signWith(obtenerClave())
                .compact();
    }

    public String obtenerUsername(String token) {
        return obtenerClaim(token, Claims::getSubject);
    }

    public Date obtenerFechaExpiracion(String token) {
        return obtenerClaim(token, Claims::getExpiration);
    }

    public boolean tokenValido(
            String token,
            UserDetails usuario
    ) {
        String username = obtenerUsername(token);

        return username.equals(usuario.getUsername())
                && !tokenExpirado(token);
    }

    private boolean tokenExpirado(String token) {
        return obtenerFechaExpiracion(token).before(new Date());
    }

    private <T> T obtenerClaim(
            String token,
            Function<Claims, T> resolver
    ) {
        Claims claims = obtenerTodosLosClaims(token);
        return resolver.apply(claims);
    }

    private Claims obtenerTodosLosClaims(String token) {
        return Jwts.parser()
                .verifyWith(obtenerClave())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey obtenerClave() {
        byte[] bytesClave = Decoders.BASE64.decode(claveSecreta);
        return Keys.hmacShaKeyFor(bytesClave);
    }
}