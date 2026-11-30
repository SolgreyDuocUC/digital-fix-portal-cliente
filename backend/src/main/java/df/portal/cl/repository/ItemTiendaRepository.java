package df.portal.cl.repository;

import df.portal.cl.model.productos.ItemTienda;
import df.portal.cl.model.productos.TipoItemTienda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ItemTiendaRepository extends JpaRepository<ItemTienda, Long> {

    Optional<ItemTienda> findByTipoAndIdMicroservicio(TipoItemTienda tipo, Long idMicroservicio);
}
