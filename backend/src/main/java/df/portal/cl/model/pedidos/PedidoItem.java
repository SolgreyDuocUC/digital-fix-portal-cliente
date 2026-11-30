package df.portal.cl.model.pedidos;

import df.portal.cl.model.productos.ItemTienda;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/** Línea de un pedido. El precio unitario es el cobrado en ese pedido (dato histórico). */
@Entity
@Table(name = "PORTAL_PEDIDO_ITEM",
        uniqueConstraints = @UniqueConstraint(name = "UK_PORTAL_PEDIDO_ITEM", columnNames = {"ID_PEDIDO", "ID_ITEM"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PedidoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPedidoItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PEDIDO", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ITEM", nullable = false)
    private ItemTienda item;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal precioUnitario;

    public BigDecimal getSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }
}
