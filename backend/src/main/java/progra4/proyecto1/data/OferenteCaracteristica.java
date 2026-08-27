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
@Table(name = "oferente_caracteristica")
public class OferenteCaracteristica {

    // ── LLAVE PRIMARIA ──
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── RELACIÓN CON OFERENTE ──
    // Muchas habilidades pertenecen a un solo oferente
    @ManyToOne
    @JoinColumn(name = "oferente_id", nullable = false)
    @JsonIgnore
    // @JsonIgnore → evita el ciclo infinito: Oferente → caracteristicas → oferente → ...
    // Cuando el API devuelve un Oferente con su lista de OferenteCaracteristica,
    // Jackson no intentará serializar el oferente dentro de cada OferenteCaracteristica
    private Oferente oferente;

    // ── RELACIÓN CON CARACTERISTICA ──
    // Muchas habilidades pueden apuntar a la misma característica
    @ManyToOne
    @JoinColumn(name = "caracteristica_id", nullable = false)
    private Caracteristica caracteristica;

    // ── NIVEL DEL OFERENTE ──
    // El nivel que tiene el oferente en esta característica
    // 1 = Básico, 2 = Intermedio, 3 = Avanzado, 4 = Experto
    @Column(name = "nivel", nullable = false)
    private int nivel;
}