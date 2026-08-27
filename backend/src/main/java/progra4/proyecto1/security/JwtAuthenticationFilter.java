package progra4.proyecto1.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro que se ejecuta UNA VEZ por petición HTTP (OncePerRequestFilter).
 *
 * Su trabajo es:
 *   1. Leer el header "Authorization: Bearer <token>"
 *   2. Si el token es válido, extraer el correo y el rol
 *   3. Crear una autenticación de Spring Security y ponerla en el contexto
 *   4. Continuar con la cadena de filtros
 *
 * Si no hay token o es inválido, simplemente no se autentica al usuario
 * y Spring Security aplicará las reglas de autorización normalmente.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // ── PASO 1: Leer el header de autorización ──
        String authHeader = request.getHeader("Authorization");

        // Si no hay header o no tiene el formato "Bearer ...", continuar sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // ── PASO 2: Extraer el token ──
        // El token viene después de "Bearer " (7 caracteres)
        String token = authHeader.substring(7);

        // ── PASO 3: Validar el token y autenticar al usuario ──
        if (jwtService.validarToken(token)) {
            String correo = jwtService.extraerCorreo(token);
            String rol    = jwtService.extraerRol(token);

            // Spring Security requiere el prefijo "ROLE_" para que hasRole() funcione
            // Ejemplo: rol="ADMIN" → authority="ROLE_ADMIN"
            SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + rol);

            // Crear el objeto de autenticación:
            //   - principal = correo del usuario (para poder obtenerlo en los controllers)
            //   - credentials = null (ya validamos con el token, no necesitamos clave)
            //   - authorities = lista con el rol
            UsernamePasswordAuthenticationToken autenticacion =
                    new UsernamePasswordAuthenticationToken(correo, null, List.of(authority));

            // Colocar la autenticación en el contexto de seguridad de Spring
            // Esto le dice a Spring: "este usuario está autenticado con este rol"
            SecurityContextHolder.getContext().setAuthentication(autenticacion);
        }

        // ── PASO 4: Continuar con la cadena de filtros ──
        filterChain.doFilter(request, response);
    }
}
