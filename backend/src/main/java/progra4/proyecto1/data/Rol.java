package progra4.proyecto1.data;

/**
 * Enum que representa los tres roles del sistema.
 * Se usa en el JWT para saber qué tipo de usuario está logueado
 * y en SecurityConfig para proteger las rutas por rol.
 *
 * ADMIN   → administrador del sistema (aprueba empresas y oferentes)
 * EMPRESA → empresa que publica puestos y busca candidatos
 * OFERENTE → persona que busca empleo y sube su CV
 */
public enum Rol {
    ADMIN,
    EMPRESA,
    OFERENTE
}
