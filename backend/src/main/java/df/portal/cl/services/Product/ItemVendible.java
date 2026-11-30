package df.portal.cl.services.Product;

import df.portal.cl.model.productos.TipoItemTienda;

import java.math.BigDecimal;

/**
 * Datos vigentes de un repuesto o servicio, tal como los informa su microservicio.
 * No se persiste: el precio y el stock siempre se consultan en vivo.
 *
 * @param stock null para servicios (se coordinan por agenda, no por stock).
 */
public record ItemVendible(
        TipoItemTienda tipo,
        Long idMicroservicio,
        String codigo,
        String nombre,
        BigDecimal precio,
        Integer stock,
        boolean activo
) {

    /** Se puede vender ahora: activo y, si es repuesto, con stock. */
    public boolean disponibleParaVenta() {
        if (!activo) {
            return false;
        }
        return tipo == TipoItemTienda.SERVICIO || (stock != null && stock > 0);
    }
}
