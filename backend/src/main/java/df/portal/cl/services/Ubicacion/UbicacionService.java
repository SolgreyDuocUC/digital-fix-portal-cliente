package df.portal.cl.services.Ubicacion;

import df.portal.cl.remote.ordenes.OrdenesDtos.ComunaRemota;
import df.portal.cl.remote.ordenes.OrdenesDtos.RegionRemota;

import java.util.List;

/**
 * Regiones y comunas de Chile. La fuente es ms-workorders (el mismo catálogo con que se validan
 * las direcciones de las órdenes), así el idComuna que elige el cliente siempre es aceptado.
 * El portal solo guarda el idComuna; los nombres se resuelven aquí.
 */
public interface UbicacionService {

    List<RegionRemota> regiones();

    List<ComunaRemota> comunas(Long idRegion);

    /** Nombre de la comuna y su región; ambos null si no se conoce o la central no responde. */
    NombreUbicacion nombres(Long idComuna);

    record NombreUbicacion(String comuna, String region) {
        public static final NombreUbicacion DESCONOCIDA = new NombreUbicacion(null, null);
    }
}
