package df.portal.cl.services.Product;

import df.portal.cl.model.productos.TipoItemTienda;

/**
 * Consulta un repuesto (ms-catalog) o servicio (ms-workorders) con sus datos vigentes.
 * El catálogo público no pasa por aquí: el frontend del portal consulta ms-catalog directo.
 */
public interface ProductService {

    /**
     * @throws df.portal.cl.exceptions.NegocioException 404 si el ítem no existe.
     */
    ItemVendible consultar(TipoItemTienda tipo, Long idMicroservicio);
}
