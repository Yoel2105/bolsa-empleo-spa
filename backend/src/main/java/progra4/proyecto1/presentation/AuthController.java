package progra4.proyecto1.presentation;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import progra4.proyecto1.data.Admin;
import progra4.proyecto1.data.Empresa;
import progra4.proyecto1.data.Oferente;
import progra4.proyecto1.logic.AdminService;
import progra4.proyecto1.logic.EmpresaService;
import progra4.proyecto1.logic.OferenteService;
import progra4.proyecto1.presentation.dto.*;
import progra4.proyecto1.security.JwtService;

/**
 * Controller de autenticación — rutas públicas que no requieren JWT.
 *
 * POST /api/auth/login              → login para los 3 roles
 * POST /api/auth/registro/empresa   → registro de nueva empresa
 * POST /api/auth/registro/oferente  → registro de nuevo oferente
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AdminService adminService;

    @Autowired
    private EmpresaService empresaService;

    @Autowired
    private OferenteService oferenteService;

    // ══════════════════════════════════════════════════════════════
    // LOGIN UNIFICADO
    // ══════════════════════════════════════════════════════════════

    /**
     * Autentica a cualquier tipo de usuario (Admin, Empresa u Oferente).
     * Retorna un JWT si las credenciales son correctas.
     *
     * Body: { "correo": "...", "clave": "...", "rol": "ADMIN|EMPRESA|OFERENTE" }
     * Respuesta 200: { token, rol, id, nombre, correo }
     * Respuesta 401: credenciales incorrectas
     * Respuesta 403: cuenta pendiente de aprobación
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {

        String rol = request.getRol().toUpperCase();

        switch (rol) {

            case "ADMIN": {
                // El admin ingresa con su identificación (no correo)
                Admin admin = adminService.login(request.getCorreo(), request.getClave());
                if (admin == null) {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MensajeDTO("Identificación o clave incorrectos"));
                }
                String token = jwtService.generarToken(admin.getIdentificacion(), "ADMIN", admin.getId());
                return ResponseEntity.ok(new LoginResponseDTO(token, "ADMIN", admin.getId(), admin.getNombre(), admin.getIdentificacion()));
            }

            case "EMPRESA": {
                // Verificar correo + clave (BCrypt) + que esté aprobada
                Empresa empresa = empresaService.verificarLogin(request.getCorreo(), request.getClave());
                if (empresa == null) {
                    // Distinguir entre credenciales incorrectas y cuenta no aprobada
                    Empresa existente = empresaService.buscarPorCorreo(request.getCorreo());
                    if (existente != null && !existente.isAprobada()) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(new MensajeDTO("Tu cuenta está pendiente de aprobación por el administrador"));
                    }
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MensajeDTO("Correo o clave incorrectos"));
                }
                String token = jwtService.generarToken(empresa.getCorreo(), "EMPRESA", empresa.getId());
                return ResponseEntity.ok(new LoginResponseDTO(token, "EMPRESA", empresa.getId(), empresa.getNombre(), empresa.getCorreo()));
            }

            case "OFERENTE": {
                // Verificar correo + clave (BCrypt) + que esté aprobado
                Oferente oferente = oferenteService.verificarLogin(request.getCorreo(), request.getClave());
                if (oferente == null) {
                    Oferente existente = oferenteService.buscarPorCorreo(request.getCorreo());
                    if (existente != null && !existente.isAprobado()) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(new MensajeDTO("Tu cuenta está pendiente de aprobación por el administrador"));
                    }
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MensajeDTO("Correo o clave incorrectos"));
                }
                String token = jwtService.generarToken(oferente.getCorreo(), "OFERENTE", oferente.getId());
                return ResponseEntity.ok(new LoginResponseDTO(token, "OFERENTE", oferente.getId(), oferente.getNombre(), oferente.getCorreo()));
            }

            default:
                return ResponseEntity.badRequest()
                    .body(new MensajeDTO("Rol inválido. Use ADMIN, EMPRESA u OFERENTE"));
        }
    }

    // ══════════════════════════════════════════════════════════════
    // REGISTRO
    // ══════════════════════════════════════════════════════════════

    /**
     * Registra una nueva empresa (queda pendiente de aprobación).
     * Body: EmpresaRegistroDTO
     * Respuesta 201: empresa creada, pendiente de aprobación
     * Respuesta 400: validación fallida o correo ya registrado
     */
    @PostMapping("/registro/empresa")
    public ResponseEntity<?> registrarEmpresa(@Valid @RequestBody EmpresaRegistroDTO dto) {

        // Verificar que las claves coincidan
        if (!dto.getClave().equals(dto.getConfirmarClave())) {
            return ResponseEntity.badRequest()
                .body(new MensajeDTO("Las contraseñas no coinciden"));
        }

        // Verificar que el correo no esté ya registrado
        if (empresaService.buscarPorCorreo(dto.getCorreo()) != null) {
            return ResponseEntity.badRequest()
                .body(new MensajeDTO("Ya existe una empresa registrada con ese correo"));
        }

        // Crear la entidad y registrar (el service hashea la clave con BCrypt)
        Empresa empresa = new Empresa();
        empresa.setNombre(dto.getNombre());
        empresa.setLocalizacion(dto.getLocalizacion());
        empresa.setCorreo(dto.getCorreo());
        empresa.setTelefono(dto.getTelefono());
        empresa.setDescripcion(dto.getDescripcion());
        empresa.setClave(dto.getClave()); // el service la hashea

        empresaService.registrar(empresa);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new MensajeDTO("Registro exitoso. Un administrador revisará tu solicitud pronto."));
    }

    /**
     * Registra un nuevo oferente (queda pendiente de aprobación).
     * Body: OferenteRegistroDTO
     * Respuesta 201: oferente creado, pendiente de aprobación
     * Respuesta 400: validación fallida o correo ya registrado
     */
    @PostMapping("/registro/oferente")
    public ResponseEntity<?> registrarOferente(@Valid @RequestBody OferenteRegistroDTO dto) {

        // Verificar que las claves coincidan
        if (!dto.getClave().equals(dto.getConfirmarClave())) {
            return ResponseEntity.badRequest()
                .body(new MensajeDTO("Las contraseñas no coinciden"));
        }

        // Verificar que el correo no esté ya registrado
        if (oferenteService.buscarPorCorreo(dto.getCorreo()) != null) {
            return ResponseEntity.badRequest()
                .body(new MensajeDTO("Ya existe una cuenta registrada con ese correo"));
        }

        // Crear la entidad y registrar (el service hashea la clave con BCrypt)
        Oferente oferente = new Oferente();
        oferente.setIdentificacion(dto.getIdentificacion());
        oferente.setNombre(dto.getNombre());
        oferente.setPrimerApellido(dto.getPrimerApellido());
        oferente.setNacionalidad(dto.getNacionalidad());
        oferente.setTelefono(dto.getTelefono());
        oferente.setCorreo(dto.getCorreo());
        oferente.setLugarResidencia(dto.getLugarResidencia());
        oferente.setClave(dto.getClave()); // el service la hashea

        oferenteService.registrar(oferente);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new MensajeDTO("Registro exitoso. Un administrador revisará tu solicitud pronto."));
    }
}
