package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import progra4.proyecto1.data.Oferente;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO de salida para mostrar un candidato (oferente) con su coincidencia.
 * Se usa en GET /api/empresa/candidatos?puestoId=X
 *
 * El campo "coincidencia" es el porcentaje de requisitos del puesto
 * que el candidato cumple (calculado en OferenteService).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatoDTO {

    private Long id;
    private String nombre;
    private String primerApellido;
    private String correo;
    private String telefono;
    private String lugarResidencia;
    private String nacionalidad;

    // Porcentaje de coincidencia con el puesto (0-100)
    private int coincidencia;

    // Indica si el candidato tiene CV subido (habilita el botón de descarga)
    private boolean tieneCV;

    // Lista de habilidades del candidato
    private List<HabilidadDTO> habilidades;

    /**
     * Convierte un Oferente + su coincidencia en este DTO.
     * Mapea cada OferenteCaracteristica a HabilidadDTO.
     */
    public static CandidatoDTO desde(Oferente oferente, int coincidencia) {
        List<HabilidadDTO> habs = List.of();
        if (oferente.getCaracteristicas() != null) {
            habs = oferente.getCaracteristicas().stream()
                .map(oc -> new HabilidadDTO(
                    oc.getId(),
                    oc.getCaracteristica().getId(),
                    oc.getCaracteristica().getNombre(),
                    oc.getNivel()
                ))
                .collect(Collectors.toList());
        }

        return new CandidatoDTO(
            oferente.getId(),
            oferente.getNombre(),
            oferente.getPrimerApellido(),
            oferente.getCorreo(),
            oferente.getTelefono(),
            oferente.getLugarResidencia(),
            oferente.getNacionalidad(),
            coincidencia,
            oferente.getCurriculumPdf() != null && !oferente.getCurriculumPdf().isEmpty(),
            habs
        );
    }
}
