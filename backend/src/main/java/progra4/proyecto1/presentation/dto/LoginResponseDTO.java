package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * DTO de respuesta al hacer login exitoso.
 * El frontend guarda el token en localStorage y lo envía
 * en cada petición protegida como: Authorization: Bearer <token>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    // Token JWT firmado — el frontend lo guarda en localStorage
    private String token;

    // Rol del usuario: ADMIN, EMPRESA u OFERENTE
    // El frontend usa esto para decidir a qué dashboard redirigir
    private String rol;

    // Id de la entidad en la BD (empresa_id, oferente_id, admin_id)
    // Útil para el frontend al mostrar datos del usuario logueado
    private Long id;

    // Nombre para mostrar en la interfaz ("Bienvenido, TechCorp Solutions")
    private String nombre;

    // Correo o identificación del usuario logueado
    private String correo;
}
