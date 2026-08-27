package progra4.proyecto1.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "caracteristica")
public class Caracteristica {

    // ── LLAVE PRIMARIA ──
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── NOMBRE ──
    @Column(name = "nombre", nullable = false)
    private String nombre;

    // ── RELACIÓN JERÁRQUICA ──
    // Una característica puede tener un padre (es opcional, nullable = true)
    // Ejemplo:
    //   "Lenguajes de programación" → padre = null (es raíz)
    //   "Java"                      → padre = "Lenguajes de programación"
    //   "CSS"                       → padre = "Tecnologías Web"
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "padre_id")
    // @ManyToOne → muchas características pueden tener el mismo padre
    // @JoinColumn → en la tabla "caracteristica" se crea una columna "padre_id"
    //               que guarda el id del padre
    // FetchType.LAZY → no carga el padre automáticamente (evita consultas innecesarias)
    @JsonIgnore
    // @JsonIgnore → evita el ciclo infinito al serializar a JSON
    // (hijo → padre → hijos del padre → hijo → ...)
    private Caracteristica padre;

    // ── HIJOS ──
    // Lista de características que tienen a esta como padre
    // Ejemplo: "Lenguajes de programación" tiene hijos: Java, C#, Python...
    @OneToMany(mappedBy = "padre", cascade = CascadeType.ALL)
    // @OneToMany → una característica puede tener muchos hijos
    // mappedBy = "padre" → le dice a JPA que la relación ya está
    //                      definida en el atributo "padre" de arriba
    // cascade = ALL → si se elimina una categoría, se eliminan sus hijos también
    private List<Caracteristica> hijos;
}