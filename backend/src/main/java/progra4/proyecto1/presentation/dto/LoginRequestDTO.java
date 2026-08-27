package progra4.proyecto1.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * DTO para recibir las credenciales de login desde el frontend.
 * El campo "correo" se usa como identificador:
 *   - EMPRESA  → correo de la empresa
 *   - OFERENTE → correo del oferente
 *   - ADMIN    → identificacion del administrador
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {

    @NotBlank(message = "El correo o identificación es obligatorio")
    private String correo;

    @NotBlank(message = "La clave es obligatoria")
    private String clave;

    // Rol del usuario que intenta iniciar sesión: ADMIN, EMPRESA u OFERENTE
    @NotBlank(message = "El rol es obligatorio")
    private String rol;
}
