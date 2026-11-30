package df.portal.cl.model.pedidos;

import df.portal.cl.model.cupones.Cupon;
import df.portal.cl.model.usuarios.Usuario;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido confirmado por un cliente en el portal. Guarda el detalle comercial (líneas, cupón y
 * descuento aplicado). El estado técnico vive en la orden de trabajo de ms-workorders
 * (idOrdenTrabajo) y se consulta en vivo; aquí solo se guarda el último conocido para mostrar
 * algo si la central no responde.
 *
 * Subtotal y total no se guardan: se calculan desde las líneas y el descuento.
 */
@Entity
@Table(name = "PORTAL_PEDIDO")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPedido;

    /** Código que ve el cliente, ej. PED-7K2M9Q. */
    @Column(nullable = false, length = 20, unique = true)
    private String codigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_USUARIO", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private Long idOrdenTrabajo;

    @Column(nullable = false, length = 30)
    private String ultimoEstadoConocido;

    /** Reserva de stock en ms-catalog que ms-workorders confirma al crear la orden. */
    @Column(length = 40)
    private String tokenReservaStock;

    // Dirección de atención (la comuna es del catálogo de ms-workorders)
    @Column(nullable = false, length = 120)
    private String calle;

    @Column(nullable = false, length = 10)
    private String numero;

    @Column(length = 60)
    private String detalleDireccion;

    @Column(nullable = false)
    private Long idComuna;

    @Column(length = 120)
    private String horarioPreferido;

    @Column(length = 400)
    private String notas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_CUPON")
    private Cupon cupon;

    /** Descuento del cupón en el momento de la compra (CLP). */
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal descuento;

    @Column(nullable = false)
    private OffsetDateTime fechaCreacion;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("idPedidoItem ASC")
    @Builder.Default
    private List<PedidoItem> items = new ArrayList<>();

    public void agregarItem(PedidoItem item) {
        item.setPedido(this);
        items.add(item);
    }

    public BigDecimal getSubtotal() {
        return items.stream().map(PedidoItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotal() {
        return getSubtotal().subtract(descuento);
    }

    public String getCodigoCupon() {
        return cupon != null ? cupon.getCodigo() : null;
    }

    /** "Calle 123, depto 4, Comuna" (la comuna llega resuelta desde el catálogo de ubicaciones). */
    public String direccionTexto(String nombreComuna) {
        String base = calle + " " + numero
                + (detalleDireccion != null && !detalleDireccion.isBlank() ? ", " + detalleDireccion : "");
        return nombreComuna != null && !nombreComuna.isBlank() ? base + ", " + nombreComuna : base;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreacion == null) {
            fechaCreacion = OffsetDateTime.now();
        }
        if (descuento == null) {
            descuento = BigDecimal.ZERO;
        }
    }
}
