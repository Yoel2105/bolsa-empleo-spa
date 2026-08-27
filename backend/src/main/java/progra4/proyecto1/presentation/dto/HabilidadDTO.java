package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * DTO que representa UNA habilidad u oferta de nivel para una característica.
 * Se reutiliza para:
 *   - Habilidades de un oferente (OferenteCaracteristica)
 *   - Requisitos de un puesto    (PuestoCaracteristica)
 *   - Crear/actualizar habilidades del oferente (PUT /api/oferente/habilidades)
 *   - Crear requisitos de un puesto             (POST /api/empresa/puestos)
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HabilidadDTO {

    // Id del registro OferenteCaracteristica o PuestoCaracteristica en la BD
    // Null cuando se envía para crear uno nuevo
    private Long id;

    // Id de la característica a la que hace referencia
    private Long caracteristicaId;

    // Nombre de la característica (solo para respuestas al cliente)
    private String caracteristicaNombre;

    // Nivel: 1=Básico, 2=Intermedio, 3=Avanzado, 4=Experto
    private int nivel;

    // Convierte el número de nivel a texto para mostrar en la UI
    public String getNivelTexto() {
        return switch (nivel) {
            case 1 -> "Básico";
            case 2 -> "Intermedio";
            case 3 -> "Avanzado";
            case 4 -> "Experto";
            default -> "Desconocido";
        };
    }
}
