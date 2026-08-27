package progra4.proyecto1.data;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OferenteCaracteristicaRepository extends JpaRepository<OferenteCaracteristica, Long> {

    List<OferenteCaracteristica> findByOferente(Oferente oferente);

    void deleteByOferente(Oferente oferente);

    OferenteCaracteristica findByOferenteAndCaracteristica(Oferente oferente, Caracteristica caracteristica);
}
