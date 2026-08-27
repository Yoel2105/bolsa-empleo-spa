package progra4.proyecto1.presentation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import progra4.proyecto1.data.*;
import progra4.proyecto1.logic.CaracteristicaService;
import progra4.proyecto1.logic.OferenteService;
import progra4.proyecto1.logic.PuestoService;
import progra4.proyecto1.presentation.dto.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para funcionalidades del oferente autenticado.
 * Todas las rutas requieren token JWT con rol OFERENTE (configurado en SecurityConfig).
 *
 * GET  /api/oferente/perfil       → datos del oferente logueado
 * PUT  /api/oferente/perfil       → actualizar datos del perfil
 * GET  /api/oferente/habilidades  → lista de habilidades del oferente
 * PUT  /api/oferente/habilidades  → reemplazar habilidades completas
 * POST /api/oferente/habilidades  → agregar una nueva habilidad
 * DELETE /api/oferente/habilidades/{id} → eliminar una habilidad
 * POST /api/oferente/cv           → subir PDF del CV (multipart)
 * GET  /api/oferente/puestos      → puestos coincidentes con sus habilidades
 */
@RestController
@RequestMapping("/api/oferente")
public class OferenteController {

    @Autowired
    private OferenteService oferenteService;

    @Autowired
    private CaracteristicaService caracteristicaService;

    @Autowired
    private PuestoService puestoService;

    // Carpeta de destino para CVs, leída de application.properties
    @Value("${files.upload-dir}")
    private String uploadDir;

    // ── Helper: obtener el oferente logueado desde el JWT ──
    private Oferente obtenerOferenteLogueado() {
        String correo = SecurityContextHolder.getContext().getAuthentication().getName();
        return oferenteService.buscarPorCorreo(correo);
    }

    // ══════════════════════════════════════════════════════════════
    // PERFIL
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna el perfil del oferente logueado.
     */
    @GetMapping("/perfil")
    public ResponseEntity<OferenteDTO> perfil() {
        Oferente oferente = obtenerOferenteLogueado();
        if (oferente == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(OferenteDTO.desde(oferente));
    }

    /**
     * Actualiza datos del perfil del oferente (excepto correo y clave).
     * Body: { nombre, primerApellido, nacionalidad, telefono, lugarResidencia }
     */
    @PutMapping("/perfil")
    public ResponseEntity<OferenteDTO> actualizarPerfil(@RequestBody OferenteDTO dto) {
        Oferente oferente = obtenerOferenteLogueado();
        if (oferente == null) return ResponseEntity.notFound().build();

        // Solo actualizar campos editables (no correo ni clave)
        if (dto.getNombre() != null)          oferente.setNombre(dto.getNombre());
        if (dto.getPrimerApellido() != null)   oferente.setPrimerApellido(dto.getPrimerApellido());
        if (dto.getNacionalidad() != null)     oferente.setNacionalidad(dto.getNacionalidad());
        if (dto.getTelefono() != null)         oferente.setTelefono(dto.getTelefono());
        if (dto.getLugarResidencia() != null)  oferente.setLugarResidencia(dto.getLugarResidencia());

        oferenteService.guardar(oferente);
        return ResponseEntity.ok(OferenteDTO.desde(oferente));
    }

    // ══════════════════════════════════════════════════════════════
    // HABILIDADES
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna todas las habilidades del oferente logueado.
     */
    @GetMapping("/habilidades")
    public ResponseEntity<List<HabilidadDTO>> listarHabilidades() {
        Oferente oferente = obtenerOferenteLogueado();
        if (oferente == null) return ResponseEntity.notFound().build();

        List<HabilidadDTO> habilidades = oferenteService.obtenerHabilidades(oferente)
            .stream()
            .map(oc -> new HabilidadDTO(
                oc.getId(),
                oc.getCaracteristica().getId(),
                oc.getCaracteristica().getNombre(),
                oc.getNivel()
            ))
            .collect(Collectors.toList());

        return ResponseEntity.ok(habilidades);
    }

    /**
     * Agrega UNA nueva habilidad al perfil del oferente.
     * Body: { "caracteristicaId": 6, "nivel": 3 }
     */
    @PostMapping("/habilidades")
    public ResponseEntity<?> agregarHabilidad(@RequestBody HabilidadDTO dto) {
        Oferente oferente = obtenerOferenteLogueado();
        if (oferente == null) return ResponseEntity.notFound().build();

        Caracteristica caracteristica = caracteristicaService.buscarPorId(dto.getCaracteristicaId());
        if (caracteristica == null) {
            return ResponseEntity.badRequest().body(new MensajeDTO("Característica no encontrada"));
        }

        // El service verifica que no exista ya esta habilidad para el oferente
        oferenteService.agregarHabilidad(oferente, caracteristica, dto.getNivel());
        return ResponseEntity.status(HttpStatus.CREATED).body(new MensajeDTO("Habilidad agregada correctamente"));
    }

    /**
     * Actualiza el nivel de UNA habilidad existente.
     * Body: { "nivel": 4 }
     */
    @PutMapping("/habilidades/{id}")
    public ResponseEntity<?> actualizarHabilidad(@PathVariable Long id, @RequestBody HabilidadDTO dto) {
        oferenteService.actualizarHabilidad(id, dto.getNivel());
        return ResponseEntity.ok(new MensajeDTO("Habilidad actualizada correctamente"));
    }

    /**
     * Elimina UNA habilidad del perfil del oferente.
     */
    @DeleteMapping("/habilidades/{id}")
    public ResponseEntity<?> eliminarHabilidad(@PathVariable Long id) {
        oferenteService.eliminarHabilidad(id);
        return ResponseEntity.ok(new MensajeDTO("Habilidad eliminada correctamente"));
    }

    // ══════════════════════════════════════════════════════════════
    // CURRICULUM (CV PDF)
    // ══════════════════════════════════════════════════════════════

    /**
     * Sube o reemplaza el CV del oferente logueado.
     * Acepta multipart/form-data con campo "archivo" (PDF, máx 5MB).
     */
    @PostMapping(value = "/cv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> subirCV(@RequestParam("archivo") MultipartFile archivo) {
        Oferente oferente = obtenerOferenteLogueado();
        if (oferente == null) return ResponseEntity.notFound().build();

        // Validar que sea PDF
        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.equals(MediaType.APPLICATION_PDF_VALUE)) {
            return ResponseEntity.badRequest().body(new MensajeDTO("Solo se aceptan archivos PDF"));
        }

        // Validar tamaño (máx 5MB — también controlado en application.properties)
        if (archivo.getSize() > 5 * 1024 * 1024) {
            return ResponseEntity.badRequest().body(new MensajeDTO("El archivo no puede superar 5MB"));
        }

        try {
            // Crear la carpeta de destino si no existe
            Path carpetaDestino = Paths.get(uploadDir);
            Files.createDirectories(carpetaDestino);

            // Nombre del archivo: cv_<oferenteId>.pdf (reemplaza el anterior)
            String nombreArchivo = "cv_" + oferente.getId() + ".pdf";
            Path rutaDestino = carpetaDestino.resolve(nombreArchivo);

            // Guardar el archivo (REPLACE_EXISTING reemplaza si ya hay uno)
            Files.copy(archivo.getInputStream(), rutaDestino, StandardCopyOption.REPLACE_EXISTING);

            // Guardar la ruta en la BD
            oferente.setCurriculumPdf(rutaDestino.toString());
            oferenteService.guardar(oferente);

            return ResponseEntity.ok(new MensajeDTO("CV subido correctamente"));

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MensajeDTO("Error al guardar el archivo: " + e.getMessage()));
        }
    }

    // ══════════════════════════════════════════════════════════════
    // PUESTOS COINCIDENTES
    // ══════════════════════════════════════════════════════════════

    /**
     * Retorna todos los puestos activos (públicos y privados) con su % de coincidencia
     * respecto a las habilidades del oferente logueado.
     * Los resultados vienen ordenados de mayor a menor coincidencia.
     */
    @GetMapping("/puestos")
    public ResponseEntity<List<PuestoConCoincidenciaDTO>> puestosCoincidentes() {
        Oferente oferente = obtenerOferenteLogueado();
        if (oferente == null) return ResponseEntity.notFound().build();

        // Recargar desde BD para tener las habilidades actualizadas
        Oferente actualizado = oferenteService.buscarPorId(oferente.getId());

        List<PuestoConCoincidenciaDTO> resultado = puestoService
            .buscarPuestosParaOferente(actualizado, oferenteService)
            .stream()
            .map(pc -> PuestoConCoincidenciaDTO.desde(PuestoDTO.desde(pc.getPuesto()), pc.getCoincidencia()))
            .collect(Collectors.toList());

        return ResponseEntity.ok(resultado);
    }
}
