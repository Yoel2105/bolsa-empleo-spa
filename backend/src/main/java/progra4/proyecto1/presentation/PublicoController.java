package progra4.proyecto1.presentation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import progra4.proyecto1.logic.CaracteristicaService;
import progra4.proyecto1.logic.PuestoService;
import progra4.proyecto1.presentation.dto.CaracteristicaDTO;
import progra4.proyecto1.presentation.dto.PuestoDTO;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST con endpoints públicos — no requieren token JWT.
 * Configurado como público en SecurityConfig.
 *
 * GET /api/publico/puestos/recientes       → últimos 5 puestos públicos activos
 * GET /api/publico/puestos/buscar          → buscar puestos por características
 * GET /api/publico/caracteristicas/arbol   → árbol completo de características
 */
@RestController
@RequestMapping("/api/publico")
public class PublicoController {

    @Autowired
    private PuestoService puestoService;

    @Autowired
    private CaracteristicaService caracteristicaService;

    // ══════════════════════════════════════════════════════════════
    // PUESTOS PÚBLICOS
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna los 5 puestos públicos activos más recientes.
     * Se muestra en la página de inicio (Home.jsx) sin necesidad de login.
     */
    @GetMapping("/puestos/recientes")
    public ResponseEntity<List<PuestoDTO>> puestosRecientes() {
        List<PuestoDTO> puestos = puestoService.obtenerPublicosActivosRecientes()
            .stream()
            .map(PuestoDTO::desde)
            .collect(Collectors.toList());
        return ResponseEntity.ok(puestos);
    }

    /**
     * Busca puestos públicos activos por lista de características.
     *
     * Query param: ?caracteristicaIds=1,2,3 (opcional)
     * Si no se envía, retorna todos los puestos públicos activos.
     *
     * La búsqueda retorna puestos que requieran AL MENOS UNA de las características indicadas.
     */
    @GetMapping("/puestos/buscar")
    public ResponseEntity<List<PuestoDTO>> buscarPuestos(
            @RequestParam(required = false) List<Long> caracteristicaIds) {

        List<PuestoDTO> resultados;

        if (caracteristicaIds == null || caracteristicaIds.isEmpty()) {
            // Sin filtro → todos los puestos públicos activos
            resultados = puestoService.obtenerPublicosActivos()
                .stream()
                .map(PuestoDTO::desde)
                .collect(Collectors.toList());
        } else {
            // Con filtro → puestos que tengan al menos una de las características indicadas
            resultados = puestoService.obtenerPublicosActivos()
                .stream()
                .filter(puesto -> puesto.getCaracteristicas() != null &&
                    puesto.getCaracteristicas().stream()
                        .anyMatch(pc -> caracteristicaIds.contains(pc.getCaracteristica().getId())))
                .map(PuestoDTO::desde)
                .collect(Collectors.toList());
        }

        return ResponseEntity.ok(resultados);
    }

    // ══════════════════════════════════════════════════════════════
    // ÁRBOL DE CARACTERÍSTICAS
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna todas las características en estructura de árbol jerárquico.
     * Se usa en el componente ArbolCaracteristicas.jsx para mostrar los filtros de búsqueda.
     *
     * Respuesta:
     * [
     *   { "id": 1, "nombre": "Lenguajes de Programación",
     *     "hijos": [
     *       { "id": 6, "nombre": "Java", "hijos": [] },
     *       ...
     *     ]
     *   },
     *   ...
     * ]
     */
    @GetMapping("/caracteristicas/arbol")
    public ResponseEntity<List<CaracteristicaDTO>> arbolCaracteristicas() {
        List<CaracteristicaDTO> arbol = caracteristicaService.obtenerRaices()
            .stream()
            .map(CaracteristicaDTO::desde)
            .collect(Collectors.toList());
        return ResponseEntity.ok(arbol);
    }
}
