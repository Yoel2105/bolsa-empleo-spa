package progra4.proyecto1.data;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OferenteRepository extends JpaRepository<Oferente, Long> {

    // Busca un oferente por su correo (para el login)
    // SELECT * FROM oferente WHERE correo = ?
    Oferente findByCorreo(String correo);

    // Trae todos los oferentes pendientes o aprobados
    // SELECT * FROM oferente WHERE aprobado = ?
    List<Oferente> findByAprobado(boolean aprobado);

    // Obtiene solo los oferentes APROBADOS (para búsqueda de candidatos)
    List<Oferente> findByAprobadoTrue();
}