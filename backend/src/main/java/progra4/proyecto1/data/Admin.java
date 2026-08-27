package progra4.proyecto1.data;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "admin")
public class Admin {

    // ── LLAVE PRIMARIA ──
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── DATOS DE ACCESO ──
    // El enunciado dice que el admin ingresa con identificacion y clave
    // unique = true → no pueden existir dos admins con la misma identificacion
    @Column(name = "identificacion", nullable = false, unique = true)
    private String identificacion;

    @Column(name = "clave", nullable = false)
    private String clave;

    // ── NOMBRE ──
    // Para mostrar en el dashboard quien esta logueado
    @Column(name = "nombre", nullable = false)
    private String nombre;
}