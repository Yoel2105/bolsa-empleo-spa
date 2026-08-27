package progra4.proyecto1.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "puesto")
public class Puesto {

    // ── LLAVE PRIMARIA ──
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── DATOS DEL PUESTO ──
    @Column(name = "descripcion", nullable = false, length = 500)
    private String descripcion;

    @Column(name = "salario", nullable = false)
    private Double salario;

    // Tipo de publicacion: true = publico, false = privado
    // El enunciado dice que la empresa decide si es publico o privado
    @Column(name = "es_publico", nullable = false)
    private boolean esPublico;

    // Estado: true = activo, false = desactivado
    // La empresa puede desactivar un puesto cuando ya encontro candidato
    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    // Fecha en que se registro el puesto
    // LocalDate = solo fecha (sin hora) en Java
    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    // ── RELACIÓN CON EMPRESA ──
    // Muchos puestos pueden pertenecer a una sola empresa
    @ManyToOne
    @JoinColumn(name = "empresa_id", nullable = false)
    // En la tabla "puesto" se crea una columna "empresa_id"
    // que guarda el id de la empresa que publicó este puesto
    private Empresa empresa;

    // ── RELACIÓN CON CARACTERISTICA ──
    // Un puesto puede requerir muchas características
    // Una característica puede ser requerida por muchos puestos
    // Esto es una relación MANY TO MANY con una tabla intermedia
    @OneToMany(mappedBy = "puesto", cascade = CascadeType.ALL)
    // cascade = CascadeType.ALL → si se elimina el puesto,
    // se eliminan también sus requisitos de características
    private List<PuestoCaracteristica> caracteristicas;
}