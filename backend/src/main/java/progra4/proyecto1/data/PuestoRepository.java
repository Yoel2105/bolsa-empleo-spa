package progra4.proyecto1.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PuestoRepository extends JpaRepository<Puesto, Long> {

    List<Puesto> findByEmpresa(Empresa empresa);

    List<Puesto> findByEsPublicoAndActivo(boolean esPublico, boolean activo);

    List<Puesto> findByEmpresaAndActivo(Empresa empresa, boolean activo);

    // Todos los puestos activos (públicos y privados) — visibles para oferentes logueados
    List<Puesto> findByActivo(boolean activo);

    // Obtiene los 5 puestos públicos activos más recientes (ordenados por fecha DESC)
    @Query(value = "SELECT * FROM puesto WHERE es_publico = true AND activo = true ORDER BY fecha_registro DESC LIMIT 5", nativeQuery = true)
    List<Puesto> findTop5PublicoActivosRecientes();

    // Busca puestos públicos activos que contengan la palabra clave en la descripción
    @Query("SELECT p FROM Puesto p WHERE p.esPublico = true AND p.activo = true AND LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Puesto> buscarPorDescripcion(@Param("keyword") String keyword);

    // Busca puestos públicos activos que tengan una característica específica con nivel >= al requerido
    @Query("SELECT DISTINCT p FROM Puesto p " +
           "INNER JOIN p.caracteristicas pc " +
           "WHERE p.esPublico = true AND p.activo = true " +
           "AND pc.caracteristica.id = :caracteristicaId " +
           "AND pc.nivel >= :nivelMinimo")
    List<Puesto> buscarPorCaracteristica(@Param("caracteristicaId") Long caracteristicaId, @Param("nivelMinimo") int nivelMinimo);

    // Busca puestos por descripción Y característica juntos
    @Query("SELECT DISTINCT p FROM Puesto p " +
           "INNER JOIN p.caracteristicas pc " +
           "WHERE p.esPublico = true AND p.activo = true " +
           "AND LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "AND pc.caracteristica.id = :caracteristicaId " +
           "AND pc.nivel >= :nivelMinimo")
    List<Puesto> buscarPorDescripcionYCaracteristica(@Param("keyword") String keyword, 
                                                      @Param("caracteristicaId") Long caracteristicaId, 
                                                      @Param("nivelMinimo") int nivelMinimo);
    // Busca puestos por mes y año de registro
    @Query(value = "SELECT * FROM puesto WHERE MONTH(fecha_registro) = :mes AND YEAR(fecha_registro) = :anio", nativeQuery = true)
    List<Puesto> findByMesYAnio(@Param("mes") int mes, @Param("anio") int anio);

    // Cuenta puestos agrupados por año y mes
    @Query(value = "SELECT YEAR(fecha_registro) as anio, MONTH(fecha_registro) as mes, COUNT(*) as cantidad " +
            "FROM puesto GROUP BY YEAR(fecha_registro), MONTH(fecha_registro) " +
            "ORDER BY anio DESC, mes DESC", nativeQuery = true)
    List<Object[]> contarPorMes();
}
