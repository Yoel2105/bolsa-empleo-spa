package progra4.proyecto1.presentation.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * DTO genérico para respuestas simples con un mensaje de texto.
 * Se usa cuando el endpoint no tiene datos específicos que retornar
 * pero sí necesita comunicar algo al cliente.
 *
 * Ejemplo: { "mensaje": "Registro exitoso. Un administrador revisará tu solicitud." }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MensajeDTO {
    private String mensaje;
}
