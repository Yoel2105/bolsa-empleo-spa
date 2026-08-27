package progra4.proyecto1.data;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PuestoCaracteristicaRepository extends JpaRepository<PuestoCaracteristica, Long> {

    List<PuestoCaracteristica> findByPuesto(Puesto puesto);

    void deleteByPuesto(Puesto puesto);
}
