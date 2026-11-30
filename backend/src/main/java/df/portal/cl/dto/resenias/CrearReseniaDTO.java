package df.portal.cl.dto.resenias;

import df.portal.cl.model.productos.TipoItemTienda;
import df.portal.cl.model.resenias.CategoriaResenia;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Reseña de un cliente con sesión iniciada. El nombre y la comuna salen de su cuenta y los datos
 * del ítem de su microservicio: no se reciben del navegador.
 */
public record CrearReseniaDTO(
        @NotNull(message = "El ID del repuesto o servicio es obligatorio")
        Long idMicroservicio,

        @NotNull(message = "El tipo de ítem (REPUESTO o SERVICIO) es obligatorio")
        TipoItemTienda tipoItem,

        @NotNull(message = "La calificación es obligatoria")
        @Min(value = 1, message = "La calificación mínima es 1 estrella")
        @Max(value = 5, message = "La calificación máxima es 5 estrellas")
        Integer calificacion,

        @Size(max = 120, message = "El título no puede superar los 120 caracteres")
        String titulo,

        @NotBlank(message = "El comentario es obligatorio")
        @Size(max = 1000, message = "El comentario no puede superar los 1000 caracteres")
        String comentario,

        /** Opcional: si no viene, se deduce de las estrellas. */
        CategoriaResenia categoria
) {
}
