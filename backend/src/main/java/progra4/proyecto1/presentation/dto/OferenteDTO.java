package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import progra4.proyecto1.data.Oferente;

/**
 * DTO de salida para datos de oferente.
 * No incluye la clave. El campo tieneCV indica si subió un PDF.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OferenteDTO {

    private Long id;
    private String identificacion;
    private String nombre;
    private String primerApellido;
    private String nacionalidad;
    private String telefono;
    private String correo;
    private String lugarResidencia;
    private boolean aprobado;
    // Indica si el oferente tiene CV subido (el frontend muestra un botón para descargarlo)
    private boolean tieneCV;

    // Convierte una entidad Oferente en este DTO
    public static OferenteDTO desde(Oferente oferente) {
        return new OferenteDTO(
            oferente.getId(),
            oferente.getIdentificacion(),
            oferente.getNombre(),
            oferente.getPrimerApellido(),
            oferente.getNacionalidad(),
            oferente.getTelefono(),
            oferente.getCorreo(),
            oferente.getLugarResidencia(),
            oferente.isAprobado(),
            oferente.getCurriculumPdf() != null && !oferente.getCurriculumPdf().isEmpty()
        );
    }
}
