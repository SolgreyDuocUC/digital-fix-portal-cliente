package df.portal.cl.services.Product;

import df.portal.cl.exceptions.NegocioException;
import df.portal.cl.model.productos.TipoItemTienda;
import df.portal.cl.remote.catalogo.CatalogoClient;
import df.portal.cl.remote.catalogo.CatalogoDtos.ProductoCatalogo;
import df.portal.cl.remote.ordenes.OrdenesTrabajoClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Repuestos desde ms-catalog y servicios desde ms-workorders. */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final CatalogoClient catalogoClient;
    private final OrdenesTrabajoClient ordenesTrabajoClient;

    @Override
    public ItemVendible consultar(TipoItemTienda tipo, Long idMicroservicio) {
        return switch (tipo) {
            case REPUESTO -> repuesto(idMicroservicio);
            case SERVICIO -> servicio(idMicroservicio);
        };
    }

    private ItemVendible repuesto(Long id) {
        ProductoCatalogo p = catalogoClient.obtenerProducto(id);
        if (p == null) {
            throw NegocioException.noEncontrado("No existe el repuesto " + id);
        }
        return new ItemVendible(TipoItemTienda.REPUESTO, id, p.codigo(), p.nombre(), p.precio(),
                p.stock() != null ? p.stock() : 0, p.disponible());
    }

    private ItemVendible servicio(Long id) {
        return ordenesTrabajoClient.listarServicios().stream()
                .filter(s -> id.equals(s.idServicio()))
                .findFirst()
                .map(s -> new ItemVendible(TipoItemTienda.SERVICIO, id, s.codigo(), s.nombre(), s.tarifa(), null, true))
                .orElseThrow(() -> NegocioException.noEncontrado("No existe el servicio " + id));
    }
}
