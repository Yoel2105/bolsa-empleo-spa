package progra4.proyecto1.logic;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import progra4.proyecto1.data.Caracteristica;
import progra4.proyecto1.data.CaracteristicaRepository;

import java.util.List;

@Service
public class CaracteristicaService {

    @Autowired
    private CaracteristicaRepository caracteristicaRepository;

    public List<Caracteristica> obtenerRaices() {
        return caracteristicaRepository.findByPadreIsNull();
    }

    public List<Caracteristica> obtenerHijos(Caracteristica padre) {
        return caracteristicaRepository.findByPadre(padre);
    }

    public List<Caracteristica> obtenerTodas() {
        return caracteristicaRepository.findAll();
    }

    public void guardar(Caracteristica caracteristica) {
        caracteristicaRepository.save(caracteristica);
    }

    public Caracteristica buscarPorId(Long id) {
        return caracteristicaRepository.findById(id).orElse(null);
    }

    // Elimina una característica por su id (se usa en el panel del admin)
    public void eliminar(Long id) {
        caracteristicaRepository.deleteById(id);
    }
}
