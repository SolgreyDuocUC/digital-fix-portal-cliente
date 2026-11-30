package df.portal.cl.model.usuarios;

/**
 * Roles autorizados en el Portal Cliente / Comercial de DigitalFix.
 * Identidad propia del portal, separada del Entra ID del panel de gestión. El nombre del enum es la authority
 * de Spring Security (hasRole("CLIENTE") ⇔ ROLE_CLIENTE).
 */
public enum RolUsuario {
    ROLE_CLIENTE,
    ROLE_VENDEDOR,
    ROLE_MARKETING,
    ROLE_JEFE_VENTAS;

    /** Nombre sin prefijo ("CLIENTE"), para mostrar y para el frontend. */
    public String sinPrefijo() {
        return name().substring("ROLE_".length());
    }
}
