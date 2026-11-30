package df.portal.cl.services.Ubicacion;

import df.portal.cl.exceptions.ServicioExternoException;
import df.portal.cl.remote.ordenes.OrdenesDtos.ComunaRemota;
import df.portal.cl.remote.ordenes.OrdenesDtos.RegionRemota;
import df.portal.cl.remote.ordenes.OrdenesTrabajoClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Las regiones y comunas casi no cambian: se guardan en memoria después de la primera consulta. */
@Slf4j
@Service
@RequiredArgsConstructor
public class UbicacionServiceImpl implements UbicacionService {

    private final OrdenesTrabajoClient ordenesTrabajoClient;

    private volatile List<RegionRemota> regiones;
    private final Map<Long, List<ComunaRemota>> comunasPorRegion = new ConcurrentHashMap<>();
    private volatile Map<Long, NombreUbicacion> nombresPorComuna;

    @Override
    public List<RegionRemota> regiones() {
        List<RegionRemota> cache = regiones;
        if (cache == null) {
            cache = List.copyOf(ordenesTrabajoClient.listarRegiones());
            regiones = cache;
        }
        return cache;
    }

    @Override
    public List<ComunaRemota> comunas(Long idRegion) {
        return comunasPorRegion.computeIfAbsent(idRegion,
                id -> List.copyOf(ordenesTrabajoClient.listarComunas(id)));
    }

    @Override
    public NombreUbicacion nombres(Long idComuna) {
        if (idComuna == null) {
            return NombreUbicacion.DESCONOCIDA;
        }
        try {
            return indiceDeComunas().getOrDefault(idComuna, NombreUbicacion.DESCONOCIDA);
        } catch (ServicioExternoException ex) {
            // Sin la central se muestra el resto de los datos; el índice se reintenta en la próxima consulta.
            log.warn("No se pudo resolver la comuna {}: {}", idComuna, ex.getMessage());
            return NombreUbicacion.DESCONOCIDA;
        }
    }

    private Map<Long, NombreUbicacion> indiceDeComunas() {
        Map<Long, NombreUbicacion> cache = nombresPorComuna;
        if (cache == null) {
            Map<Long, NombreUbicacion> indice = new HashMap<>();
            for (RegionRemota region : regiones()) {
                for (ComunaRemota comuna : comunas(region.idRegion())) {
                    indice.put(comuna.idComuna(), new NombreUbicacion(comuna.nombre(), region.nombre()));
                }
            }
            cache = Map.copyOf(indice);
            nombresPorComuna = cache;
        }
        return cache;
    }
}
