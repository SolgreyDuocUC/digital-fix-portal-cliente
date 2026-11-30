package df.portal.cl.model.usuarios;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Usuario del portal: cliente o equipo comercial (vendedor, marketing, jefe de ventas).
 * Identidad propia del portal: la contraseña se guarda con BCrypt y el portal emite su JWT.
 *
 * El RUT es la llave con la que ms-workorders reconoce al cliente al recibir su primer pedido.
 * De la comuna solo se guarda el ID (el catálogo de comunas y regiones es de ms-workorders).
 */
@Entity
@Table(name = "PORTAL_USUARIO")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUsuario;

    /** Formato 12.345.678-5. Solo clientes; el equipo comercial no lo necesita. */
    @Column(length = 12, unique = true)
    private String rut;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(length = 80)
    private String apellidos;

    /** Si el cliente es empresa o condominio: con este nombre se registra en la orden de trabajo. */
    @Column(length = 150)
    private String razonSocial;

    @Column(nullable = false, length = 254, unique = true)
    private String email;

    /** Hash BCrypt, nunca la contraseña en claro. */
    @Column(name = "PASSWORD_HASH", nullable = false, length = 100)
    private String password;

    @Column(length = 20)
    private String telefono;

    @Column(length = 200)
    private String direccion;

    private Long idComuna;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RolUsuario rol;

    @Column(nullable = false)
    private boolean activo;

    @Column(nullable = false)
    private OffsetDateTime fechaCreacion;

    private OffsetDateTime fechaActualizacion;

    public String getNombreCompleto() {
        if (apellidos == null || apellidos.isBlank()) {
            return nombre;
        }
        return nombre + " " + apellidos;
    }

    /** Nombre con que se registra al cliente en la orden de trabajo: razón social o nombre completo. */
    public String getNombreCliente() {
        return razonSocial != null && !razonSocial.isBlank() ? razonSocial : getNombreCompleto();
    }

    @PrePersist
    void alCrear() {
        if (fechaCreacion == null) {
            fechaCreacion = OffsetDateTime.now();
        }
    }

    @PreUpdate
    void alActualizar() {
        fechaActualizacion = OffsetDateTime.now();
    }
}
