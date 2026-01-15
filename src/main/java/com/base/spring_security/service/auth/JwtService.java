package com.base.spring_security.service.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {

    /* Clave secreta usada para firmar los JWT (se lee desde application.properties) */
    @Value("${security.jwt.secret}")
    private String SECRET_KEY;

    /* Tiempo de expiración del token en minutos (se lee desde application.properties) */
    @Value("${security.expiration-in-minutes}")
    private Long EXPIRATION_IN_MINUTES;

    /* Método que genera un JWT válido y firmado */
    public String generateJwt(UserDetails user, Map<String, Object> extraClaims) {

        /* Fecha y hora en que el token es emitido */
        Date issuedAt = new Date();

        /* Fecha y hora en que el token expirará */
        Date expiration = new Date(issuedAt.getTime() + EXPIRATION_IN_MINUTES * 60_000);

        /* Se construye la clave criptográfica a partir del texto secreto */
        SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8)); // HS256


        /* Se construye el JWT usando la API moderna de JJWT */
        return Jwts.builder()
                .header()                 /* Se accede a la sección HEADER del JWT */
                .type("JWT")          /* Se define el tipo de token (typ: JWT) */
                .and()                    /* Se regresa al cuerpo del token */
                .claims(extraClaims)      /* Claims personalizados (roles, permisos, etc.) */
                .subject(user.getUsername()) /* Usuario dueño del token */
                .issuedAt(issuedAt)       /* Fecha de emisión */
                .expiration(expiration)   /* Fecha de expiración */
                .signWith(key)            /* Se firma el token con la clave secreta */
                .compact();               /* Se genera el JWT final como String */
    }

    /* Extrae el username (subject) contenido dentro del JWT */
    public String extractUsername(String token) {

    /* Obtiene todos los claims del token y devuelve el "subject",
       que en nuestro caso es el username del usuario */
        return extractAllClaims(token).getSubject();
    }

    /* Verifica si el token ya expiró */
    public boolean isTokenExpired(String token) {

    /* Compara la fecha de expiración del token contra la fecha actual.
       Si la fecha de expiración es anterior a hoy → el token está expirado */
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    /* Válida que el token pertenezca al usuario y que aún no haya expirado */
    public boolean isTokenValid(String token, UserDetails user) {

        /* Extrae el username que viene dentro del token */
        String username = extractUsername(token);

    /* El token es válido solo si:
       - El username del token coincide con el del usuario cargado
       - El token NO está expirado */
        return username.equals(user.getUsername()) && !isTokenExpired(token);
    }

    /* Extrae todos los claims del JWT y valida su firma */
    private Claims extractAllClaims(String token) {

        /* Reconstruye la clave criptográfica usada para firmar el token */
        SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));

    /* Crea el parser JWT que:
       - Verifica la firma
       - Verifica que el token no haya sido modificado
       - Decodifica los datos (claims) */
        return Jwts.parser()
                .verifyWith(key)               /* Verifica la firma con la clave secreta */
                .build()
                .parseSignedClaims(token)     /* Parsea y valida el JWT */
                .getPayload();                /* Retorna el cuerpo (claims) del token */
    }



}
