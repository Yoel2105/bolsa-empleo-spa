package progra4.proyecto1.data;

// JPA — Java Persistence API
// Estas anotaciones le dicen a Spring cómo mapear
// esta clase a una tabla de MySQL
import jakarta.persistence.*;

// Lombok — igual que usa el profe en clase
// Genera automáticamente getters, setters y constructores
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
// Para cada atributo private en esta clase, creá un método para LEER su valor

@Setter
// Para cada atributo private en esta clase, creá un método para ESCRIBIR su valor

@NoArgsConstructor
// Crea un constructor que no recibe ningún parámetro
// Spring lo necesita para poder crear un objeto Empresa vacío
// cuando el usuario abre el formulario de registro

@AllArgsConstructor
// Crea un constructor que recibe TODOS los atributos como parámetros
// Para crear un objeto Empresa ya con datos desde el principio

@Entity //sin ella la clase Empresa no tiene ninguna conexión con la base de datos.
/* Esta anotación es de **JPA**, no de Lombok. Le dice a Spring
 Esta clase representa una tabla en la base de datos MySQL
 Cuando Spring arranca tu proyecto, lee todas las clases que
 tengan @Entity y verifica que existan sus tablas en MySQL*/

@Table(name = "empresa")
/* Esta anotación también es de JPA y trabaja junto con @Entity
// `@Entity` le dice *"esta clase es una tabla"*, pero
// `@Table` le dice **cómo se llama esa tabla en MySQL**:
// Sin @Table, JPA asume que la tabla se llama igual que la clase
// El problema es que MySQL en Windows no distingue mayúsculas, por eso hay que ser explícito*/

public class Empresa {

    @Id // este campo es la llave primaria
    /*Le dice a JPA:
    "Este atributo es la llave primaria de la tabla" */

    @GeneratedValue(strategy = GenerationType.IDENTITY)  // id lo genera MySQL automático (AUTO_INCREMENT)
    /*Le dice a JPA:
    "El valor de este id lo genera MySQL automáticamente"

    Ejemplo:
        primera empresa  →  id = 1
        segunda empresa  →  id = 2
        tercera empresa  →  id = 3*/

    private Long id;

    // ── DATOS DE LA EMPRESA ──
    // nullable = false → campo obligatorio (NOT NULL en MySQL)

    @Column(name = "nombre", nullable = false)
    /*@Column(name = "nombre")
    Le dice a JPA cómo se llama esta columna en MySQL.
    Igual que @Table pero para columnas.*/

    /*nullable = false
    Le dice a MySQL que esta columna es obligatoria — equivale a NOT NULL en SQL:*/

    private String nombre;
    // Declaracion variable

    @Column(name = "localizacion", nullable = false)
    private String localizacion;

    @Column(name = "correo", nullable = false, unique = true)
    // unique = true → no pueden existir dos empresas con el mismo correo
    private String correo;

    @Column(name = "telefono", nullable = false)
    private String telefono;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "clave", nullable = false)
    private String clave;

    // ── ESTADO DE APROBACIÓN ──
    // El enunciado dice que el admin debe aprobar cada empresa
    // false = pendiente (valor por defecto al registrarse)
    // true  = aprobada por el administrador
    @Column(name = "aprobada", nullable = false)
    private boolean aprobada = false;
    // `= false` → toda empresa nueva nace con `aprobada = false` automáticamente

}