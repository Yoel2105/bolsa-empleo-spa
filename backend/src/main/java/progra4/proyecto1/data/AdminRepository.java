package progra4.proyecto1.data;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    // Busca un admin por su identificacion
    // Spring genera automaticamente:
    // SELECT * FROM admin WHERE identificacion = ?
    Admin findByIdentificacion(String identificacion);
}