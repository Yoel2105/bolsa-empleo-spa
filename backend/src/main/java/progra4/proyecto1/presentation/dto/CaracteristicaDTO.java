package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import progra4.proyecto1.data.Caracteristica;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO para representar una característica con su árbol de hijos.
 *
 * Ejemplo de respuesta JSON para GET /api/publico/caracteristicas/arbol:
 * [
 *   { "id": 1, "nombre": "Lenguajes de Programación",
 *     "hijos": [
 *       { "id": 6, "nombre": "Java", "hijos": [] },
 *       { "id": 7, "nombre": "Python", "hijos": [] }
 *     ]
 *   }
 * ]
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CaracteristicaDTO {

    private Long id;
    private String nombre;
    // Lista de características hijas (subcategorías)
    private List<CaracteristicaDTO> hijos;

    /**
     * Convierte una entidad Caracteristica en este DTO de forma recursiva.
     * Los hijos se convierten también a CaracteristicaDTO.
     */
    public static CaracteristicaDTO desde(Caracteristica c) {
        List<CaracteristicaDTO> hijosDTO = (c.getHijos() != null)
            ? c.getHijos().stream()
                .map(CaracteristicaDTO::desde)
                .collect(Collectors.toList())
            : List.of();

        return new CaracteristicaDTO(c.getId(), c.getNombre(), hijosDTO);
    }
}
