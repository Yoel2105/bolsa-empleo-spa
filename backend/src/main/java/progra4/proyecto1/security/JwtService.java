package progra4.proyecto1.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio para todo lo relacionado con JWT:
 *   - Generar tokens al hacer login
 *   - Validar tokens en cada petición
 *   - Extraer datos (correo, rol, id) del token
 *
 * Usa la librería JJWT 0.12.x con firma HMAC-SHA256.
 */
@Service
public class JwtService {

    // Clave secreta leída de application.properties
    @Value("${jwt.secret}")
    private String secretString;

    // Tiempo de expiración en milisegundos leído de application.properties
    @Value("${jwt.expiration}")
    private long expiration;

    // ── CLAVE SECRETA ──
    // Convierte el string de la config en una clave criptográfica
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secretString.getBytes());
    }

    // ── GENERAR TOKEN ──
    /**
     * Genera un JWT firmado con los datos del usuario.
     * @param correo  el correo (subject del token)
     * @param rol     el rol: ADMIN, EMPRESA u OFERENTE
     * @param id      el id de la entidad en la BD
     */
    public String generarToken(String correo, String rol, Long id) {
        // Claims adicionales que se incluirán en el token
        Map<String, Object> claims = new HashMap<>();
        claims.put("rol", rol);
        claims.put("id", id);

        return Jwts.builder()
                .claims(claims)                        // datos extras
                .subject(correo)                       // sujeto = correo del usuario
                .issuedAt(new Date())                  // fecha de emisión = ahora
                .expiration(new Date(System.currentTimeMillis() + expiration)) // fecha de expiración
                .signWith(getSecretKey())              // firma con HMAC-SHA256
                .compact();                            // construye el string JWT
    }

    // ── EXTRAER CLAIMS ──
    // Decodifica el token y retorna todos sus datos internos
    private Claims extraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())   // verifica la firma
                .build()
                .parseSignedClaims(token)     // parsea el token
                .getPayload();               // retorna el cuerpo (claims)
    }

    // ── EXTRAER DATOS INDIVIDUALES ──

    // Retorna el correo del usuario (guardado como subject del token)
    public String extraerCorreo(String token) {
        return extraerClaims(token).getSubject();
    }

    // Retorna el rol del usuario (ADMIN, EMPRESA u OFERENTE)
    public String extraerRol(String token) {
        return extraerClaims(token).get("rol", String.class);
    }

    // Retorna el id de la entidad en la BD (empresa_id, oferente_id, etc.)
    public Long extraerId(String token) {
        // JJWT deserializa números como Integer por defecto,
        // por eso se hace la conversión explícita a Long
        Object idObj = extraerClaims(token).get("id");
        if (idObj instanceof Integer) {
            return ((Integer) idObj).longValue();
        }
        return (Long) idObj;
    }

    // ── VALIDAR TOKEN ──
    /**
     * Retorna true si el token tiene firma válida y no está expirado.
     * Retorna false si está alterado, expirado o mal formado.
     */
    public boolean validarToken(String token) {
        try {
            extraerClaims(token); // lanza excepción si el token no es válido
            return true;
        } catch (Exception e) {
            // Token inválido: firma incorrecta, expirado o malformado
            return false;
        }
    }
}
