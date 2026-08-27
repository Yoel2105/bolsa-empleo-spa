package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import progra4.proyecto1.data.Puesto;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO de salida para representar un puesto de trabajo.
 * Incluye el nombre de la empresa (en vez de toda la entidad Empresa)
 * y la lista de requisitos convertida a HabilidadDTO.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PuestoDTO {

    private Long id;
    private String descripcion;
    private Double salario;
    private boolean esPublico;
    private boolean activo;
    private LocalDate fechaRegistro;

    // Datos de la empresa que publicó el puesto
    private Long empresaId;
    private String empresaNombre;

    // Requisitos del puesto: qué características y a qué nivel se necesitan
    private List<HabilidadDTO> caracteristicas;

    /**
     * Convierte una entidad Puesto en este DTO.
     * Mapea cada PuestoCaracteristica a HabilidadDTO.
     */
    public static PuestoDTO desde(Puesto puesto) {
        List<HabilidadDTO> reqs = (puesto.getCaracteristicas() != null)
            ? puesto.getCaracteristicas().stream()
                .map(pc -> new HabilidadDTO(
                    pc.getId(),
                    pc.getCaracteristica().getId(),
                    pc.getCaracteristica().getNombre(),
                    pc.getNivel()
                ))
                .collect(Collectors.toList())
            : List.of();

        return new PuestoDTO(
            puesto.getId(),
            puesto.getDescripcion(),
            puesto.getSalario(),
            puesto.isEsPublico(),
            puesto.isActivo(),
            puesto.getFechaRegistro(),
            puesto.getEmpresa().getId(),
            puesto.getEmpresa().getNombre(),
            reqs
        );
    }
}
