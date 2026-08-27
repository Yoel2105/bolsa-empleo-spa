package progra4.proyecto1.data;
import org.springframework.data.jpa.repository.JpaRepository;
/*Importa JpaRepository que es una interfaz de Spring.
Es la que da todos los métodos para hablar con MySQL sin escribir SQL*/

/* Spring genera automáticamente estos métodos:

   findAll()                → trae todas las empresas
   findById(id)             → busca por id
   save(empresa)            → guarda o actualiza
   delete(empresa)          → elimina
   existsById(id)           → verifica si existe
   count()                  → cuenta cuántas hay */

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    /*Una interface solo declara qué métodos existen
    sin escribir cómo funcionan. Spring se encarga de escribir el código*/

    /*extends significa que EmpresaRepository hereda todo lo que tiene JpaRepository.
    Es como decir: "Quiero todo lo que ya tiene JpaRepository, pero aplicado a Empresa"*/

    /*Los valores entre <> Son los datos con los que va a trabajar, en este caso
    la clase (modelo) y el tipo del ID */

    // Métodos personalizados
    Empresa findByCorreo(String correo);

    // Lo usará el admin para listar empresas pendientes de aprobación
    java.util.List<Empresa> findByAprobada(boolean aprobada);

}