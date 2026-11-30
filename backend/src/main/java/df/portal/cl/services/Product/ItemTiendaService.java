package df.portal.cl.services.Product;

import df.portal.cl.model.productos.ItemTienda;
import df.portal.cl.repository.ItemTiendaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Mantiene PORTAL_ITEM: una fila por repuesto o servicio usado en pedidos o reseñas,
 * con el código y nombre más recientes que informó su microservicio.
 */
@Service
@RequiredArgsConstructor
public class ItemTiendaService {

    private final ItemTiendaRepository itemTiendaRepository;

    /** Crea la referencia si no existe o le actualiza código y nombre. Se une a la transacción en curso. */
    @Transactional(propagation = Propagation.REQUIRED)
    public ItemTienda registrar(ItemVendible vigente) {
        ItemTienda item = itemTiendaRepository
                .findByTipoAndIdMicroservicio(vigente.tipo(), vigente.idMicroservicio())
                .orElseGet(() -> ItemTienda.builder()
                        .tipo(vigente.tipo())
                        .idMicroservicio(vigente.idMicroservicio())
                        .build());
        item.actualizarDatos(vigente.codigo(), vigente.nombre());
        return itemTiendaRepository.save(item);
    }
}
