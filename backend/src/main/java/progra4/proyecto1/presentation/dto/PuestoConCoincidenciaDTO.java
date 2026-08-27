package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO de salida para un puesto con su porcentaje de coincidencia con un oferente.
 * Estructura plana — todos los campos del puesto + coincidencia al mismo nivel.
 * Se usa en GET /api/oferente/puestos
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PuestoConCoincidenciaDTO {

    private Long id;
    private String descripcion;
    private Double salario;
    private boolean esPublico;
    private boolean activo;
    private LocalDate fechaRegistro;

    private Long empresaId;
    private String empresaNombre;

    private List<HabilidadDTO> caracteristicas;

    // Porcentaje de coincidencia del oferente con este puesto (0-100)
    private int coincidencia;

    /**
     * Construye este DTO a partir de un PuestoDTO ya mapeado más la coincidencia calculada.
     */
    public static PuestoConCoincidenciaDTO desde(PuestoDTO puesto, int coincidencia) {
        return new PuestoConCoincidenciaDTO(
            puesto.getId(),
            puesto.getDescripcion(),
            puesto.getSalario(),
            puesto.isEsPublico(),
            puesto.isActivo(),
            puesto.getFechaRegistro(),
            puesto.getEmpresaId(),
            puesto.getEmpresaNombre(),
            puesto.getCaracteristicas(),
            coincidencia
        );
    }
}
