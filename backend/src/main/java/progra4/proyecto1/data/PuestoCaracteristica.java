package progra4.proyecto1.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "puesto_caracteristica")
public class PuestoCaracteristica {

    // ── LLAVE PRIMARIA ──
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── RELACIÓN CON PUESTO ──
    // Muchos requisitos pertenecen a un solo puesto
    @ManyToOne
    @JoinColumn(name = "puesto_id", nullable = false)
    @JsonIgnore
    // @JsonIgnore → evita el ciclo infinito: Puesto → caracteristicas → puesto → ...
    // Al serializar un Puesto con su lista de PuestoCaracteristica,
    // Jackson no intentará serializar el puesto dentro de cada PuestoCaracteristica
    private Puesto puesto;

    // ── RELACIÓN CON CARACTERISTICA ──
    // Muchos requisitos pueden apuntar a la misma característica
    @ManyToOne
    @JoinColumn(name = "caracteristica_id", nullable = false)
    private Caracteristica caracteristica;

    // ── NIVEL DESEADO ──
    // El enunciado dice "característica y nivel deseado"
    // 1 = Básico, 2 = Intermedio, 3 = Avanzado, 4 = Experto
    @Column(name = "nivel", nullable = false)
    private int nivel;
}