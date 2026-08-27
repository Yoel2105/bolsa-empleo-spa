package progra4.proyecto1.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import progra4.proyecto1.data.Oferente;
import progra4.proyecto1.data.OferenteRepository;
import progra4.proyecto1.data.OferenteCaracteristica;
import progra4.proyecto1.data.OferenteCaracteristicaRepository;
import progra4.proyecto1.data.Caracteristica;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OferenteService {

    @Autowired
    private OferenteRepository oferenteRepository;

    @Autowired
    private OferenteCaracteristicaRepository oferenteCaracteristicaRepository;

    // BCryptPasswordEncoder inyectado desde SecurityConfig
    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Oferente> obtenerPendientes() {
        return oferenteRepository.findByAprobado(false);
    }

    public void registrar(Oferente oferente) {
        oferente.setAprobado(false);
        // Hashear la clave con BCrypt antes de guardar en la BD
        oferente.setClave(passwordEncoder.encode(oferente.getClave()));
        oferenteRepository.save(oferente);
    }

    public Oferente buscarPorCorreo(String correo) {
        return oferenteRepository.findByCorreo(correo);
    }

    /**
     * Verifica las credenciales del oferente para el login.
     * Usa BCrypt para comparar la clave ingresada con el hash en la BD.
     * Retorna el oferente si las credenciales son correctas y está aprobado, null si no.
     */
    public Oferente verificarLogin(String correo, String clave) {
        Oferente oferente = oferenteRepository.findByCorreo(correo);
        if (oferente != null && passwordEncoder.matches(clave, oferente.getClave()) && oferente.isAprobado()) {
            return oferente;
        }
        return null;
    }

    public Oferente buscarPorId(Long id) {
        return oferenteRepository.findById(id).orElse(null);
    }

    public void aprobar(Long id) {
        Oferente oferente = oferenteRepository.findById(id).orElse(null);
        if (oferente != null) {
            oferente.setAprobado(true);
            oferenteRepository.save(oferente);
        }
    }

    // ════════════════════════════════════════════════════════════════
    // GESTIÓN DE HABILIDADES
    // ════════════════════════════════════════════════════════════════

    /**
     * Obtiene todas las habilidades (características) del oferente
     */
    public List<OferenteCaracteristica> obtenerHabilidades(Oferente oferente) {
        return oferenteCaracteristicaRepository.findByOferente(oferente);
    }

    /**
     * Agrega una nueva habilidad al oferente
     */
    public void agregarHabilidad(Oferente oferente, Caracteristica caracteristica, int nivel) {
        // Validar que no exista ya esta característica para este oferente
        OferenteCaracteristica existente = oferenteCaracteristicaRepository
            .findByOferenteAndCaracteristica(oferente, caracteristica);
        
        if (existente == null) {
            OferenteCaracteristica oc = new OferenteCaracteristica();
            oc.setOferente(oferente);
            oc.setCaracteristica(caracteristica);
            oc.setNivel(nivel);
            oferenteCaracteristicaRepository.save(oc);
        }
    }

    /**
     * Actualiza el nivel de una habilidad existente
     */
    public void actualizarHabilidad(Long habilidadId, int nuevoNivel) {
        OferenteCaracteristica oc = oferenteCaracteristicaRepository.findById(habilidadId).orElse(null);
        if (oc != null) {
            oc.setNivel(nuevoNivel);
            oferenteCaracteristicaRepository.save(oc);
        }
    }

    public void guardar(Oferente oferente) {
        oferenteRepository.save(oferente);
    }

    public void eliminarHabilidad(Long habilidadId) {
        if (oferenteCaracteristicaRepository.existsById(habilidadId)) {
            oferenteCaracteristicaRepository.deleteById(habilidadId);
        }
    }
    // ════════════════════════════════════════════════════════════════
    // BÚSQUEDA DE CANDIDATOS
    // ════════════════════════════════════════════════════════════════

    /**
     * Obtiene todos los oferentes aprobados
     */
    public List<Oferente> obtenerAprobados() {
        return oferenteRepository.findByAprobadoTrue();
    }

    /**
     * Calcula el porcentaje de coincidencia de un oferente con un puesto
     * Fórmula: (características que cumple) / (características requeridas) * 100
     */
    public int calcularCoincidencia(Oferente oferente, progra4.proyecto1.data.Puesto puesto) {
        // Si el puesto no tiene requisitos, coincidencia es 0
        if (puesto.getCaracteristicas() == null || puesto.getCaracteristicas().isEmpty()) {
            return 0;
        }

        // Obtener requisitos del puesto
        var requisitos = puesto.getCaracteristicas();
        int totalRequisitos = requisitos.size();

        // Obtener habilidades del oferente
        var habilidades = obtenerHabilidades(oferente);

        // Contar cuántos requisitos cumple
        int cumplidos = 0;
        for (var req : requisitos) {
            // Buscar si el oferente tiene esta característica con nivel >= al requerido
            var tieneCaracteristica = habilidades.stream()
                .anyMatch(h -> h.getCaracteristica().getId().equals(req.getCaracteristica().getId())
                           && h.getNivel() >= req.getNivel());
            
            if (tieneCaracteristica) {
                cumplidos++;
            }
        }

        // Calcular porcentaje
        double coincidencia = (double) cumplidos / totalRequisitos * 100;
        return (int) Math.round(coincidencia);
    }

    /**
     * Busca oferentes que coincidan con un puesto y calcula su % de coincidencia
     * Retorna una clase especial que incluye el oferente + su coincidencia
     */
    public List<OferenteConCoincidencia> buscarCandidatosParaPuesto(progra4.proyecto1.data.Puesto puesto) {
        return obtenerAprobados().stream()
            .map(oferente -> new OferenteConCoincidencia(oferente, calcularCoincidencia(oferente, puesto)))
            .sorted((a, b) -> Integer.compare(b.coincidencia, a.coincidencia)) // Ordenar DESC por coincidencia
            .collect(Collectors.toList());
    }

    /**
     * Clase auxiliar para transportar oferente + su coincidencia con un puesto
     */
    public static class OferenteConCoincidencia {
        public Oferente oferente;
        public int coincidencia;

        public OferenteConCoincidencia(Oferente oferente, int coincidencia) {
            this.oferente = oferente;
            this.coincidencia = coincidencia;
        }

        public Oferente getOferente() {
            return oferente;
        }

        public int getCoincidencia() {
            return coincidencia;
        }
    }
}
