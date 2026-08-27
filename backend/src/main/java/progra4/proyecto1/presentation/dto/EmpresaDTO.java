package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import progra4.proyecto1.data.Empresa;

/**
 * DTO de salida para datos de empresa.
 * No incluye la clave (nunca se envía al cliente).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaDTO {

    private Long id;
    private String nombre;
    private String localizacion;
    private String correo;
    private String telefono;
    private String descripcion;
    private boolean aprobada;

    // Constructor que convierte una entidad Empresa en este DTO
    public static EmpresaDTO desde(Empresa empresa) {
        return new EmpresaDTO(
            empresa.getId(),
            empresa.getNombre(),
            empresa.getLocalizacion(),
            empresa.getCorreo(),
            empresa.getTelefono(),
            empresa.getDescripcion(),
            empresa.isAprobada()
        );
    }
}
