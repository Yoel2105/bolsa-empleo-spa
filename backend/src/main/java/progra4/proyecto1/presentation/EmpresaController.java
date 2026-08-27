package progra4.proyecto1.presentation;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import progra4.proyecto1.data.*;
import progra4.proyecto1.logic.CaracteristicaService;
import progra4.proyecto1.logic.EmpresaService;
import progra4.proyecto1.logic.OferenteService;
import progra4.proyecto1.logic.PuestoService;
import progra4.proyecto1.presentation.dto.*;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para funcionalidades de la empresa autenticada.
 * Todas las rutas requieren token JWT con rol EMPRESA (configurado en SecurityConfig).
 *
 * GET  /api/empresa/perfil                  → datos de la empresa logueada
 * GET  /api/empresa/puestos                 → todos los puestos de la empresa
 * POST /api/empresa/puestos                 → crear nuevo puesto
 * PUT  /api/empresa/puestos/{id}/desactivar → desactivar un puesto
 * GET  /api/empresa/candidatos?puestoId=X   → candidatos con % coincidencia
 * GET  /api/empresa/candidatos/{id}         → perfil de un candidato
 * GET  /api/empresa/candidatos/{id}/cv      → descargar PDF del candidato
 */
@RestController
@RequestMapping("/api/empresa")
public class EmpresaController {

    @Autowired
    private EmpresaService empresaService;

    @Autowired
    private PuestoService puestoService;

    @Autowired
    private OferenteService oferenteService;

    @Autowired
    private CaracteristicaService caracteristicaService;

    @Autowired
    private PuestoCaracteristicaRepository puestoCaracteristicaRepository;

    // Ruta de la carpeta de uploads (de application.properties)
    @Value("${files.upload-dir}")
    private String uploadDir;

    // ── Helper: obtener la empresa logueada desde el JWT ──
    // El JwtAuthenticationFilter pone el correo como principal en el SecurityContext
    private Empresa obtenerEmpresaLogueada() {
        String correo = SecurityContextHolder.getContext().getAuthentication().getName();
        return empresaService.buscarPorCorreo(correo);
    }

    // ══════════════════════════════════════════════════════════════
    // PERFIL
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna los datos de la empresa actualmente logueada.
     */
    @GetMapping("/perfil")
    public ResponseEntity<EmpresaDTO> perfil() {
        Empresa empresa = obtenerEmpresaLogueada();
        if (empresa == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(EmpresaDTO.desde(empresa));
    }

    // ══════════════════════════════════════════════════════════════
    // PUESTOS
    // ══════════════════════════════════════════════════════════════

    /**
     * Lista todos los puestos de la empresa (activos e inactivos).
     */
    @GetMapping("/puestos")
    public ResponseEntity<List<PuestoDTO>> listarPuestos() {
        Empresa empresa = obtenerEmpresaLogueada();
        if (empresa == null) return ResponseEntity.notFound().build();

        List<PuestoDTO> puestos = puestoService.obtenerPorEmpresa(empresa)
            .stream()
            .map(PuestoDTO::desde)
            .collect(Collectors.toList());

        return ResponseEntity.ok(puestos);
    }

    /**
     * Crea un nuevo puesto para la empresa logueada.
     * Body: { descripcion, salario, esPublico, caracteristicas: [{caracteristicaId, nivel}] }
     */
    @PostMapping("/puestos")
    public ResponseEntity<PuestoDTO> crearPuesto(@Valid @RequestBody PuestoCrearDTO dto) {
        Empresa empresa = obtenerEmpresaLogueada();
        if (empresa == null) return ResponseEntity.notFound().build();

        // Crear la entidad Puesto con los datos básicos
        Puesto puesto = new Puesto();
        puesto.setDescripcion(dto.getDescripcion());
        puesto.setSalario(dto.getSalario());
        puesto.setEsPublico(dto.isEsPublico());
        puesto.setEmpresa(empresa);
        // El service asigna activo=true y fecha=hoy
        puestoService.registrar(puesto);

        // Guardar las características requeridas si se enviaron
        if (dto.getCaracteristicas() != null && !dto.getCaracteristicas().isEmpty()) {
            for (HabilidadDTO hab : dto.getCaracteristicas()) {
                Caracteristica c = caracteristicaService.buscarPorId(hab.getCaracteristicaId());
                if (c != null) {
                    PuestoCaracteristica pc = new PuestoCaracteristica();
                    pc.setPuesto(puesto);
                    pc.setCaracteristica(c);
                    pc.setNivel(hab.getNivel());
                    puestoCaracteristicaRepository.save(pc);
                }
            }
        }

        // Recargar el puesto desde BD para que incluya las características guardadas
        Puesto guardado = puestoService.buscarPorId(puesto.getId());
        return ResponseEntity.status(201).body(PuestoDTO.desde(guardado));
    }

    /**
     * Desactiva un puesto (ya no aparece en búsquedas públicas).
     * Solo puede desactivar puestos propios.
     */
    @PutMapping("/puestos/{id}/desactivar")
    public ResponseEntity<?> desactivarPuesto(@PathVariable Long id) {
        Empresa empresa = obtenerEmpresaLogueada();
        if (empresa == null) return ResponseEntity.notFound().build();

        Puesto puesto = puestoService.buscarPorId(id);
        // Verificar que el puesto exista y pertenezca a esta empresa
        if (puesto == null || !puesto.getEmpresa().getId().equals(empresa.getId())) {
            return ResponseEntity.status(403).body(new MensajeDTO("No tienes permiso para desactivar este puesto"));
        }

        puestoService.desactivar(id);
        return ResponseEntity.ok(new MensajeDTO("Puesto desactivado correctamente"));
    }

    // ══════════════════════════════════════════════════════════════
    // CANDIDATOS
    // ══════════════════════════════════════════════════════════════

    /**
     * Busca candidatos para un puesto específico y calcula su % de coincidencia.
     * Query param: ?puestoId=X (obligatorio)
     *
     * Retorna todos los oferentes aprobados ordenados por mayor coincidencia.
     */
    @GetMapping("/candidatos")
    public ResponseEntity<List<CandidatoDTO>> buscarCandidatos(@RequestParam Long puestoId) {
        Empresa empresa = obtenerEmpresaLogueada();
        if (empresa == null) return ResponseEntity.notFound().build();

        Puesto puesto = puestoService.buscarPorId(puestoId);
        // Verificar que el puesto pertenezca a esta empresa
        if (puesto == null || !puesto.getEmpresa().getId().equals(empresa.getId())) {
            return ResponseEntity.status(403).body(null);
        }

        // Usar el service existente que calcula coincidencias
        List<CandidatoDTO> candidatos = oferenteService.buscarCandidatosParaPuesto(puesto)
            .stream()
            .map(oc -> CandidatoDTO.desde(oc.getOferente(), oc.getCoincidencia()))
            .collect(Collectors.toList());

        return ResponseEntity.ok(candidatos);
    }

    /**
     * Retorna el perfil completo de un candidato (oferente aprobado).
     */
    @GetMapping("/candidatos/{id}")
    public ResponseEntity<CandidatoDTO> verCandidato(@PathVariable Long id) {
        Oferente oferente = oferenteService.buscarPorId(id);
        if (oferente == null || !oferente.isAprobado()) {
            return ResponseEntity.notFound().build();
        }
        // Coincidencia 0 al ver perfil individual (no hay puesto de contexto)
        return ResponseEntity.ok(CandidatoDTO.desde(oferente, 0));
    }

    /**
     * Descarga el CV (PDF) de un candidato.
     * Solo empresas autenticadas pueden descargar CVs.
     */
    @GetMapping("/candidatos/{id}/cv")
    public ResponseEntity<Resource> descargarCV(@PathVariable Long id) {
        Oferente oferente = oferenteService.buscarPorId(id);
        if (oferente == null || oferente.getCurriculumPdf() == null || oferente.getCurriculumPdf().isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        try {
            Path rutaArchivo = Paths.get(oferente.getCurriculumPdf());
            Resource recurso = new UrlResource(rutaArchivo.toUri());

            if (!recurso.exists() || !recurso.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String nombreDescarga = "CV_" + oferente.getNombre() + "_" + oferente.getPrimerApellido() + ".pdf";

            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreDescarga + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(recurso);

        } catch (MalformedURLException e) {
            return ResponseEntity.status(500).build();
        }
    }
}
