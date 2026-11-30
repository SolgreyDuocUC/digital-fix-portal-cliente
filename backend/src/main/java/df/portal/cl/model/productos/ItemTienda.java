package df.portal.cl.model.productos;

import jakarta.persistence.*;
import lombok.*;

/**
 * Referencia local a un repuesto (ms-catalog) o servicio (ms-workorders) que el portal vendió o
 * que un cliente reseñó. Código y nombre se guardan una sola vez aquí, y no en cada línea de pedido
 * o reseña; se refrescan con el valor del microservicio cada vez que se usa el ítem.
 * El precio y el stock no se guardan: siempre se consultan en vivo.
 */
@Entity
@Table(name = "PORTAL_ITEM",
        uniqueConstraints = @UniqueConstraint(name = "UK_PORTAL_ITEM", columnNames = {"TIPO", "ID_MICROSERVICIO"}))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemTienda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idItem;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO", nullable = false, length = 20)
    private TipoItemTienda tipo;

    /** ID del repuesto en ms-catalog o del servicio en ms-workorders. */
    @Column(name = "ID_MICROSERVICIO", nullable = false)
    private Long idMicroservicio;

    @Column(length = 30)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String nombre;

    public void actualizarDatos(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }
}
