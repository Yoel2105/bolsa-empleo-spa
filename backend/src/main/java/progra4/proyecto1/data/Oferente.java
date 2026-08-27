package progra4.proyecto1.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "oferente")
public class Oferente {

    // ── LLAVE PRIMARIA ──
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── DATOS DEL OFERENTE ──
    // unique = true → no pueden existir dos oferentes con la misma identificacion
    @Column(name = "identificacion", nullable = false, unique = true)
    private String identificacion;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "primer_apellido", nullable = false)
    private String primerApellido;

    @Column(name = "nacionalidad", nullable = false)
    private String nacionalidad;

    @Column(name = "telefono", nullable = false)
    private String telefono;

    @Column(name = "correo", nullable = false, unique = true)
    private String correo;

    @Column(name = "lugar_residencia", nullable = false)
    private String lugarResidencia;

    // ── DATOS DE ACCESO ──
    @Column(name = "clave", nullable = false)
    private String clave;

    // ── CURRICULUM ──
    // Guarda la ruta del archivo PDF subido por el oferente
    // nullable = true → es opcional, el oferente puede subirlo después
    @Column(name = "curriculum_pdf")
    private String curriculumPdf;

    // ── ESTADO DE APROBACIÓN ──
    // false = pendiente de aprobación por el administrador
    // true  = aprobado, puede ingresar al sistema
    @Column(name = "aprobado", nullable = false)
    private boolean aprobado = false;

    // ── HABILIDADES ──
    // Relación OneToMany con OferenteCaracteristica
    // Eager loading para que se carguen automáticamente cuando se obtiene un Oferente
    @OneToMany(mappedBy = "oferente", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OferenteCaracteristica> caracteristicas;
}