package progra4.proyecto1.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * DTO de entrada para crear un nuevo puesto.
 * Se usa en POST /api/empresa/puestos
 *
 * Ejemplo de body JSON:
 * {
 *   "descripcion": "Desarrollador Java Backend",
 *   "salario": 1500000,
 *   "esPublico": true,
 *   "caracteristicas": [
 *     { "caracteristicaId": 6, "nivel": 3 },
 *     { "caracteristicaId": 13, "nivel": 2 }
 *   ]
 * }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PuestoCrearDTO {

    @NotBlank(message = "La descripción del puesto es obligatoria")
    @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
    private String descripcion;

    @NotNull(message = "El salario es obligatorio")
    @Positive(message = "El salario debe ser positivo")
    private Double salario;

    // true = visible para visitantes no autenticados
    // false = solo visible para oferentes con sesión
    private boolean esPublico;

    // Lista de características requeridas con su nivel mínimo
    // Puede ser null o vacía si el puesto no tiene requisitos específicos
    private List<HabilidadDTO> caracteristicas;
}
