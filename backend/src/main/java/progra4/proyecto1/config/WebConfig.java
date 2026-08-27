package progra4.proyecto1.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuración del servidor web para soporte del SPA de React.
 *
 * Problema que resuelve:
 *   React Router maneja rutas como /login, /empresa/dashboard, /admin, etc.
 *   Si el usuario recarga la página en una de esas rutas, el navegador le
 *   pide al servidor el archivo /empresa/dashboard — que no existe en el servidor.
 *   El servidor devuelve 404.
 *
 * Solución (SPA fallback):
 *   Cualquier ruta que NO sea /api/** ni un archivo con extensión (.js, .css, .png...)
 *   debe devolver el index.html de React.
 *   React Router se encarga de mostrar el componente correcto en el cliente.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * SPA fallback: cualquier ruta que NO sea un archivo (sin punto en el último segmento)
     * se reenvía al index.html para que React Router la maneje en el cliente.
     *
     * [^\\.]*  → segmento sin punto → no es un archivo (.js, .css, .png, ...)
     *
     * Cubrimos hasta 3 niveles de profundidad:
     *   /buscar                     → nivel 1
     *   /empresa/dashboard          → nivel 2
     *   /empresa/candidatos/5       → nivel 3
     *
     * Los @RestController de /api/** tienen prioridad sobre estos view controllers,
     * por lo que las llamadas a la API nunca llegan aquí.
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/{p1:[^\\.]*}")
                .setViewName("forward:/index.html");
        registry.addViewController("/{p1:[^\\.]*}/{p2:[^\\.]*}")
                .setViewName("forward:/index.html");
        registry.addViewController("/{p1:[^\\.]*}/{p2:[^\\.]*}/{p3:[^\\.]*}")
                .setViewName("forward:/index.html");
    }
}
