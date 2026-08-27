package progra4.proyecto1.presentation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import progra4.proyecto1.data.Caracteristica;
import progra4.proyecto1.logic.AdminService;
import progra4.proyecto1.logic.CaracteristicaService;
import progra4.proyecto1.presentation.dto.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller REST para el panel de administración.
 * Todas las rutas requieren token JWT con rol ADMIN (configurado en SecurityConfig).
 *
 * GET  /api/admin/empresas/pendientes       → empresas pendientes de aprobación
 * PUT  /api/admin/empresas/{id}/aprobar     → aprobar una empresa
 * GET  /api/admin/oferentes/pendientes      → oferentes pendientes de aprobación
 * PUT  /api/admin/oferentes/{id}/aprobar    → aprobar un oferente
 * GET  /api/admin/caracteristicas           → árbol completo de características
 * POST /api/admin/caracteristicas           → crear nueva característica
 * DELETE /api/admin/caracteristicas/{id}   → eliminar característica
 * GET  /api/admin/reportes                  → datos de puestos por mes
 * GET  /api/admin/reportes/pdf              → descargar PDF del reporte
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private CaracteristicaService caracteristicaService;

    // ══════════════════════════════════════════════════════════════
    // GESTIÓN DE EMPRESAS
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna la lista de empresas que aún no han sido aprobadas.
     */
    @GetMapping("/empresas/pendientes")
    public ResponseEntity<List<EmpresaDTO>> empresasPendientes() {
        List<EmpresaDTO> empresas = adminService.obtenerEmpresasPendientes()
            .stream()
            .map(EmpresaDTO::desde)
            .collect(Collectors.toList());
        return ResponseEntity.ok(empresas);
    }

    /**
     * Aprueba una empresa por su id.
     * A partir de este momento la empresa puede hacer login.
     */
    @PutMapping("/empresas/{id}/aprobar")
    public ResponseEntity<MensajeDTO> aprobarEmpresa(@PathVariable Long id) {
        adminService.aprobarEmpresa(id);
        return ResponseEntity.ok(new MensajeDTO("Empresa aprobada correctamente"));
    }

    // ══════════════════════════════════════════════════════════════
    // GESTIÓN DE OFERENTES
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna la lista de oferentes que aún no han sido aprobados.
     */
    @GetMapping("/oferentes/pendientes")
    public ResponseEntity<List<OferenteDTO>> oferentesPendientes() {
        List<OferenteDTO> oferentes = adminService.obtenerOferentesPendientes()
            .stream()
            .map(OferenteDTO::desde)
            .collect(Collectors.toList());
        return ResponseEntity.ok(oferentes);
    }

    /**
     * Aprueba un oferente por su id.
     * A partir de este momento el oferente puede hacer login.
     */
    @PutMapping("/oferentes/{id}/aprobar")
    public ResponseEntity<MensajeDTO> aprobarOferente(@PathVariable Long id) {
        adminService.aprobarOferente(id);
        return ResponseEntity.ok(new MensajeDTO("Oferente aprobado correctamente"));
    }

    // ══════════════════════════════════════════════════════════════
    // GESTIÓN DE CARACTERÍSTICAS
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna el árbol completo de características (raíces con sus hijos).
     */
    @GetMapping("/caracteristicas")
    public ResponseEntity<List<CaracteristicaDTO>> listarCaracteristicas() {
        List<CaracteristicaDTO> arbol = caracteristicaService.obtenerRaices()
            .stream()
            .map(CaracteristicaDTO::desde)
            .collect(Collectors.toList());
        return ResponseEntity.ok(arbol);
    }

    /**
     * Crea una nueva característica.
     * Body: { "nombre": "Kotlin", "padreId": 1 }  (padreId es opcional — null = raíz)
     */
    @PostMapping("/caracteristicas")
    public ResponseEntity<CaracteristicaDTO> crearCaracteristica(@RequestBody Map<String, Object> body) {
        String nombre = (String) body.get("nombre");
        if (nombre == null || nombre.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        Caracteristica nueva = new Caracteristica();
        nueva.setNombre(nombre.trim());

        // Si se indicó un padre, asignarlo
        Object padreIdObj = body.get("padreId");
        if (padreIdObj != null) {
            Long padreId = Long.valueOf(padreIdObj.toString());
            Caracteristica padre = caracteristicaService.buscarPorId(padreId);
            nueva.setPadre(padre);
        }

        caracteristicaService.guardar(nueva);
        return ResponseEntity.status(201).body(CaracteristicaDTO.desde(nueva));
    }

    /**
     * Elimina una característica por su id.
     * Si tiene hijos, el cascade ALL los elimina también.
     */
    @DeleteMapping("/caracteristicas/{id}")
    public ResponseEntity<MensajeDTO> eliminarCaracteristica(@PathVariable Long id) {
        Caracteristica c = caracteristicaService.buscarPorId(id);
        if (c == null) {
            return ResponseEntity.notFound().build();
        }
        caracteristicaService.eliminar(id);
        return ResponseEntity.ok(new MensajeDTO("Característica eliminada correctamente"));
    }

    // ══════════════════════════════════════════════════════════════
    // REPORTES
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna los datos de puestos agrupados por mes para mostrar en tabla/gráfico.
     * Respuesta: [ { "anio": 2026, "mes": 1, "cantidad": 4 }, ... ]
     */
    @GetMapping("/reportes")
    public ResponseEntity<List<Map<String, Object>>> reportes() {
        String[] meses = {"","Enero","Febrero","Marzo","Abril","Mayo","Junio",
                "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"};

        List<Map<String, Object>> datos = adminService.obtenerPuestosPorMes()
            .stream()
            .map(fila -> Map.<String, Object>of(
                "anio",     fila[0],
                "mes",      ((Number) fila[1]).intValue(),
                "mesNombre", meses[((Number) fila[1]).intValue()],
                "cantidad", fila[2]
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(datos);
    }

    /**
     * Genera y descarga el reporte en formato PDF.
     * Usa OpenPDF (librería del Proyecto 1) para construir el documento.
     */
    @GetMapping("/reportes/pdf")
    public ResponseEntity<byte[]> descargarReportePDF() {
        byte[] pdf = adminService.generarReportePDF();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"reporte-puestos.pdf\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }
}
