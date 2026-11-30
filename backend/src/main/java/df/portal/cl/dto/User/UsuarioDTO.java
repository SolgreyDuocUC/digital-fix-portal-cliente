package df.portal.cl.dto.User;

import df.portal.cl.model.usuarios.Usuario;
import df.portal.cl.services.Ubicacion.UbicacionService.NombreUbicacion;

public record UsuarioDTO(
        Long id,
        String rut,
        String nombre,
        String apellidos,
        String nombreCompleto,
        String razonSocial,
        String email,
        String telefono,
        String direccion,
        Long idComuna,
        String comuna,
        String region,
        String rol
) {
    /** Comuna y región llegan resueltas: el usuario solo guarda el idComuna. */
    public static UsuarioDTO from(Usuario u, NombreUbicacion ubicacion) {
        return new UsuarioDTO(u.getIdUsuario(), u.getRut(), u.getNombre(), u.getApellidos(), u.getNombreCompleto(),
                u.getRazonSocial(), u.getEmail(), u.getTelefono(), u.getDireccion(), u.getIdComuna(),
                ubicacion.comuna(), ubicacion.region(), u.getRol().sinPrefijo());
    }
}
