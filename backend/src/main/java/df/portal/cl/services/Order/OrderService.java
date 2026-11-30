package df.portal.cl.services.Order;

import df.portal.cl.dto.Order.PedidoCreateDTO;
import df.portal.cl.dto.Order.PedidoResponseDTO;

import java.util.List;

/**
 * Pedidos del portal. El portal orquesta, los microservicios ejecutan:
 *   precios vigentes → cupón → reserva de stock (ms-catalog) → Orden de Trabajo (ms-workorders) → pedido local.
 * El estado de cada pedido es el de su OT, consultado en vivo.
 */
public interface OrderService {

    PedidoResponseDTO crear(Long idUsuario, PedidoCreateDTO dto);

    /** Pedidos del portal y OT que la central creó para el cliente, más recientes primero. */
    List<PedidoResponseDTO> misPedidos(Long idUsuario);

    /** Por código de pedido ("PED-...") o de seguimiento de una OT del cliente ("OT-123"). */
    PedidoResponseDTO obtener(Long idUsuario, String codigo);
}
