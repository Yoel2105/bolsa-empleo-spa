package progra4.proyecto1.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import progra4.proyecto1.security.JwtAuthenticationFilter;

import java.util.List;

/**
 * Configuración central de seguridad de la aplicación.
 *
 * Define:
 *   - Rutas públicas (sin autenticación)
 *   - Rutas protegidas por rol (ADMIN, EMPRESA, OFERENTE)
 *   - Integración del filtro JWT
 *   - Política de sesiones STATELESS (sin cookies de sesión)
 *   - Configuración de CORS para el frontend React
 *   - Bean de BCrypt para encriptar contraseñas
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // Origen permitido para CORS (frontend de React en desarrollo)
    @Value("${cors.allowed-origins}")
    private String allowedOrigins;

    /**
     * Cadena de filtros de seguridad — define todas las reglas de la aplicación.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ── CSRF deshabilitado ──
            // La API REST es stateless y usa JWT, no cookies de sesión,
            // por lo que los ataques CSRF no aplican
            .csrf(AbstractHttpConfigurer::disable)

            // ── Sesiones STATELESS ──
            // Spring Security NO crea ni usa HttpSession
            // El estado del usuario vive solo en el token JWT
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // ── CORS ──
            // Permite peticiones desde el frontend React (configurado abajo)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // ── REGLAS DE AUTORIZACIÓN ──
            // La seguridad de la app SPA se aplica a nivel de API, no de página.
            // El frontend (React Router) gestiona la UI de autorización.
            .authorizeHttpRequests(auth -> auth

                // Rutas de API protegidas por rol
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/empresa/**").hasRole("EMPRESA")
                .requestMatchers("/api/oferente/**").hasRole("OFERENTE")

                // Todo lo demás es público:
                //  - /api/auth/**   → login y registro
                //  - /api/publico/** → búsquedas sin cuenta
                //  - /**, /assets/**, /index.html → SPA + archivos estáticos
                .anyRequest().permitAll()
            )

            // ── FILTRO JWT ──
            // Se ejecuta ANTES del filtro estándar de autenticación de Spring
            // para que el contexto de seguridad ya tenga al usuario cuando
            // Spring evalúa las reglas de autorización
            .addFilterBefore(jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Bean para encriptar contraseñas con BCrypt.
     * Se inyecta en los services donde se registra o verifica una clave.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configuración de CORS:
     * Permite que el frontend de React (en localhost:5173 durante desarrollo)
     * pueda hacer peticiones al backend (en localhost:8080).
     * En producción no es necesario porque frontend y backend sirven desde el mismo origen.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Origen permitido (frontend de Vite en desarrollo)
        config.setAllowedOrigins(List.of(allowedOrigins));

        // Métodos HTTP que el frontend puede usar
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Headers que el frontend puede enviar
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));

        // Headers que el frontend puede leer de la respuesta
        config.setExposedHeaders(List.of("Authorization"));

        // Permitir envío de credenciales (necesario para algunos flujos)
        config.setAllowCredentials(true);

        // Aplicar esta configuración a TODAS las rutas del backend
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
