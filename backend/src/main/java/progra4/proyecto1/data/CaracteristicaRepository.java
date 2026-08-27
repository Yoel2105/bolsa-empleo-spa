package progra4.proyecto1.data;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaracteristicaRepository extends JpaRepository<Caracteristica, Long> {

    List<Caracteristica> findByPadreIsNull();

    List<Caracteristica> findByPadre(Caracteristica padre);
}
