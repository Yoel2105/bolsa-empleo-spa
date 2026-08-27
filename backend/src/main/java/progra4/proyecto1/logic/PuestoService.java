package progra4.proyecto1.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import progra4.proyecto1.data.Empresa;
import progra4.proyecto1.data.Puesto;
import progra4.proyecto1.data.PuestoRepository;
import progra4.proyecto1.data.Oferente;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PuestoService {

    @Autowired
    private PuestoRepository puestoRepository;

    public void registrar(Puesto puesto) {
        puesto.setActivo(true);
        puesto.setFechaRegistro(LocalDate.now());
        puestoRepository.save(puesto);
    }

    public List<Puesto> obtenerPorEmpresa(Empresa empresa) {
        return puestoRepository.findByEmpresa(empresa);
    }

    public List<Puesto> obtenerPublicosActivos() {
        return puestoRepository.findByEsPublicoAndActivo(true, true);
    }

    // Todos los puestos activos (públicos + privados), visible para oferentes logueados
    public List<Puesto> obtenerTodosActivos() {
        return puestoRepository.findByActivo(true);
    }

    public List<Puesto> obtenerPublicosActivosRecientes() {
        return puestoRepository.findTop5PublicoActivosRecientes();
    }

    public List<Puesto> obtenerActivosPorEmpresa(Empresa empresa) {
        return puestoRepository.findByEmpresaAndActivo(empresa, true);
    }

    public Puesto buscarPorId(Long id) {
        return puestoRepository.findById(id).orElse(null);
    }

    public void desactivar(Long id) {
        Puesto puesto = puestoRepository.findById(id).orElse(null);
        if (puesto != null) {
            puesto.setActivo(false);
            puestoRepository.save(puesto);
        }
    }

    /**
     * Busca puestos públicos activos según criterios de búsqueda
     * Si no se proporciona caracteristicaId, busca solo por palabra clave
     * Si no se proporciona keyword, busca solo por característica
     */
    public List<Puesto> buscar(String keyword, Long caracteristicaId, Integer nivel) {
        // Nivel por defecto es 1 (básico)
        if (nivel == null) {
            nivel = 1;
        }

        // Si se especificaron ambos filtros
        if (keyword != null && !keyword.trim().isEmpty() && caracteristicaId != null) {
            return puestoRepository.buscarPorDescripcionYCaracteristica(keyword, caracteristicaId, nivel);
        }
        // Si solo se especificó característica
        else if (caracteristicaId != null) {
            return puestoRepository.buscarPorCaracteristica(caracteristicaId, nivel);
        }
        // Si solo se especificó palabra clave
        else if (keyword != null && !keyword.trim().isEmpty()) {
            return puestoRepository.buscarPorDescripcion(keyword);
        }
        // Si no se especificó nada, retorna todos los públicos activos
        else {
            return obtenerPublicosActivos();
        }
    }

    /**
     * Busca puestos públicos activos que coincidan con las habilidades del oferente
     * Retorna una clase especial que incluye el puesto + su coincidencia
     */
    public List<PuestoConCoincidencia> buscarPuestosParaOferente(Oferente oferente, OferenteService oferenteService) {
        return obtenerTodosActivos().stream()
            .map(puesto -> new PuestoConCoincidencia(puesto, calcularCoincidenciaEnPuesto(oferente, puesto, oferenteService)))
            .sorted((a, b) -> Integer.compare(b.coincidencia, a.coincidencia))
            .collect(Collectors.toList());
    }

    /**
     * Calcula qué porcentaje de un puesto coincide con las habilidades del oferente
     * (cuántos requisitos del puesto tiene el oferente) / (total requisitos)
     */
    private int calcularCoincidenciaEnPuesto(Oferente oferente, Puesto puesto, OferenteService oferenteService) {
        if (puesto.getCaracteristicas() == null || puesto.getCaracteristicas().isEmpty()) {
            return 0;
        }

        var requisitos = puesto.getCaracteristicas();
        int totalRequisitos = requisitos.size();
        var habilidades = oferenteService.obtenerHabilidades(oferente);

        int cumplidos = 0;
        for (var req : requisitos) {
            var tieneCaracteristica = habilidades.stream()
                .anyMatch(h -> h.getCaracteristica().getId().equals(req.getCaracteristica().getId())
                           && h.getNivel() >= req.getNivel());
            if (tieneCaracteristica) {
                cumplidos++;
            }
        }

        double coincidencia = (double) cumplidos / totalRequisitos * 100;
        return (int) Math.round(coincidencia);
    }

    /**
     * Clase auxiliar para transportar puesto + su coincidencia con un oferente
     */
    public static class PuestoConCoincidencia {
        public Puesto puesto;
        public int coincidencia;

        public PuestoConCoincidencia(Puesto puesto, int coincidencia) {
            this.puesto = puesto;
            this.coincidencia = coincidencia;
        }

        public Puesto getPuesto() {
            return puesto;
        }

        public int getCoincidencia() {
            return coincidencia;
        }
    }
}
