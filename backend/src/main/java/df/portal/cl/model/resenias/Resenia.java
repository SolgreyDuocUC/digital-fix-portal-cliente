package df.portal.cl.model.resenias;

import df.portal.cl.model.productos.ItemTienda;
import df.portal.cl.model.usuarios.Usuario;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Opinión de un cliente sobre un repuesto o servicio. Nombre y comuna de quien la escribe salen
 * de su usuario; el equipo comercial la modera y puede registrar un plan de mejora.
 */
@Entity
@Table(name = "PORTAL_RESENIA")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Resenia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idResenia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ITEM", nullable = false)
    private ItemTienda item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_USUARIO", nullable = false)
    private Usuario usuario;

    /** 1 a 5 estrellas. */
    @Column(nullable = false)
    private Integer calificacion;

    @Column(length = 120)
    private String titulo;

    @Column(nullable = false, length = 1000)
    private String comentario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private CategoriaResenia categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private EstadoResenia estado;

    @Column(length = 1000)
    private String planAccionMejora;

    /** Integrante del equipo comercial que registró el plan de mejora. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_RESPONSABLE_MEJORA")
    private Usuario responsableMejora;

    private OffsetDateTime fechaAccionMejora;

    @Column(nullable = false)
    private OffsetDateTime fechaCreacion;

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = OffsetDateTime.now();
        }
        if (estado == null) {
            estado = EstadoResenia.PUBLICADA;
        }
        if (categoria == null && calificacion != null) {
            categoria = CategoriaResenia.inferirPorEstrellas(calificacion);
        }
    }

    public void registrarMejora(String planMejora, Usuario responsable) {
        this.planAccionMejora = planMejora;
        this.responsableMejora = responsable;
        this.fechaAccionMejora = OffsetDateTime.now();
    }
}
