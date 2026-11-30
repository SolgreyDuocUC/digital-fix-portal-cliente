package df.portal.cl.dto.resenias;

import df.portal.cl.model.productos.TipoItemTienda;
import df.portal.cl.model.resenias.CategoriaResenia;
import df.portal.cl.model.resenias.EstadoResenia;
import df.portal.cl.model.resenias.Resenia;

import java.time.OffsetDateTime;

/**
 * Reseña para mostrar. Los campos del ítem, del cliente y del responsable salen de sus tablas;
 * la comuna y la compra verificada se resuelven al armar la respuesta.
 */
public record ReseniaResponseDTO(
        Long idResenia,
        Long idMicroservicio,
        TipoItemTienda tipoItem,
        String codigoItem,
        String nombreItem,
        Long idUsuario,
        String nombreCliente,
        String comuna,
        Integer calificacion,
        String titulo,
        String comentario,
        CategoriaResenia categoria,
        EstadoResenia estado,
        boolean compraVerificada,
        String planAccionMejora,
        String usuarioAccionMejora,
        OffsetDateTime fechaAccionMejora,
        OffsetDateTime fechaCreacion
) {
    public static ReseniaResponseDTO from(Resenia r, String comuna, boolean compraVerificada) {
        return new ReseniaResponseDTO(
                r.getIdResenia(),
                r.getItem().getIdMicroservicio(),
                r.getItem().getTipo(),
                r.getItem().getCodigo(),
                r.getItem().getNombre(),
                r.getUsuario().getIdUsuario(),
                r.getUsuario().getNombreCompleto(),
                comuna,
                r.getCalificacion(),
                r.getTitulo(),
                r.getComentario(),
                r.getCategoria(),
                r.getEstado(),
                compraVerificada,
                r.getPlanAccionMejora(),
                r.getResponsableMejora() != null ? r.getResponsableMejora().getNombreCompleto() : null,
                r.getFechaAccionMejora(),
                r.getFechaCreacion()
        );
    }
}
