package df.portal.cl.repository;

import df.portal.cl.model.pedidos.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"items", "items.item", "cupon"})
    List<Pedido> findByUsuario_IdUsuarioOrderByFechaCreacionDesc(Long idUsuario);

    @EntityGraph(attributePaths = {"items", "items.item", "cupon"})
    Optional<Pedido> findByCodigoAndUsuario_IdUsuario(String codigo, Long idUsuario);

    boolean existsByCodigo(String codigo);

    /** Si el cliente compró ese ítem en el portal (reseña con compra verificada). */
    boolean existsByUsuario_IdUsuarioAndItems_Item_IdItem(Long idUsuario, Long idItem);
}
