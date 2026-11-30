package df.portal.cl.services.Resenia;

import df.portal.cl.dto.resenias.CrearReseniaDTO;
import df.portal.cl.dto.resenias.RegistrarAccionMejoraDTO;
import df.portal.cl.dto.resenias.ReseniaResponseDTO;
import df.portal.cl.dto.resenias.ResumenCalificacionesDTO;
import df.portal.cl.exceptions.NegocioException;
import df.portal.cl.model.productos.ItemTienda;
import df.portal.cl.model.productos.TipoItemTienda;
import df.portal.cl.model.resenias.CategoriaResenia;
import df.portal.cl.model.resenias.EstadoResenia;
import df.portal.cl.model.resenias.Resenia;
import df.portal.cl.model.usuarios.Usuario;
import df.portal.cl.repository.PedidoRepository;
import df.portal.cl.repository.ReseniaRepository;
import df.portal.cl.repository.UsuarioRepository;
import df.portal.cl.services.Product.ItemTiendaService;
import df.portal.cl.services.Product.ProductService;
import df.portal.cl.services.Ubicacion.UbicacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class ReseniaServiceImpl implements ReseniaService {

    private final ReseniaRepository reseniaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final ProductService productService;
    private final ItemTiendaService itemTiendaService;
    private final UbicacionService ubicacionService;

    @Override
    public ReseniaResponseDTO crear(CrearReseniaDTO dto, Long idCliente) {
        Usuario cliente = usuario(idCliente);
        // El ítem se valida contra su microservicio (no se confía en el nombre que mande el navegador).
        ItemTienda item = itemTiendaService.registrar(productService.consultar(dto.tipoItem(), dto.idMicroservicio()));

        Resenia resenia = reseniaRepository.save(Resenia.builder()
                .item(item)
                .usuario(cliente)
                .calificacion(dto.calificacion())
                .titulo(textoOpcional(dto.titulo()))
                .comentario(dto.comentario().strip())
                .categoria(dto.categoria() != null ? dto.categoria() : CategoriaResenia.inferirPorEstrellas(dto.calificacion()))
                .estado(EstadoResenia.PUBLICADA)
                .build());
        return respuesta(resenia);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReseniaResponseDTO> listarPublicadasPorItem(TipoItemTienda tipoItem, Long idMicroservicio) {
        return publicadasDe(tipoItem, idMicroservicio).stream().map(this::respuesta).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenCalificacionesDTO obtenerResumenCalificacionesPorItem(TipoItemTienda tipoItem, Long idMicroservicio) {
        return resumen(publicadasDe(tipoItem, idMicroservicio));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReseniaResponseDTO> listarParaAuditoria(EstadoResenia estado, CategoriaResenia categoria) {
        List<Resenia> resultado;
        if (estado != null && categoria != null) {
            resultado = reseniaRepository.findByCategoriaAndEstadoOrderByFechaCreacionDesc(categoria, estado);
        } else if (estado != null) {
            resultado = reseniaRepository.findByEstadoOrderByFechaCreacionDesc(estado);
        } else if (categoria != null) {
            resultado = reseniaRepository.findByCategoriaOrderByFechaCreacionDesc(categoria);
        } else {
            resultado = reseniaRepository.findAllByOrderByFechaCreacionDesc();
        }
        return resultado.stream().map(this::respuesta).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenCalificacionesDTO obtenerMetricasGenerales() {
        return resumen(reseniaRepository.findByEstadoOrderByFechaCreacionDesc(EstadoResenia.PUBLICADA));
    }

    @Override
    public ReseniaResponseDTO registrarAccionMejora(Long idResenia, RegistrarAccionMejoraDTO dto, Long idResponsable) {
        Resenia resenia = resenia(idResenia);
        resenia.registrarMejora(dto.planAccionMejora().strip(), usuario(idResponsable));
        return respuesta(resenia);
    }

    @Override
    public ReseniaResponseDTO cambiarEstado(Long idResenia, EstadoResenia nuevoEstado) {
        Resenia resenia = resenia(idResenia);
        resenia.setEstado(nuevoEstado);
        return respuesta(resenia);
    }

    @Override
    public void eliminar(Long idResenia) {
        reseniaRepository.delete(resenia(idResenia));
    }

    // ---------------------------------------------------------------------

    private List<Resenia> publicadasDe(TipoItemTienda tipo, Long idMicroservicio) {
        return reseniaRepository.findByItem_TipoAndItem_IdMicroservicioAndEstadoOrderByFechaCreacionDesc(
                tipo, idMicroservicio, EstadoResenia.PUBLICADA);
    }

    /** Promedio, totales por categoría y desglose por estrellas de un conjunto de reseñas. */
    static ResumenCalificacionesDTO resumen(List<Resenia> resenias) {
        Map<Integer, Long> desglose = new LinkedHashMap<>();
        for (int estrellas = 5; estrellas >= 1; estrellas--) {
            int e = estrellas;
            desglose.put(e, resenias.stream().filter(r -> r.getCalificacion() == e).count());
        }
        double promedio = resenias.stream().mapToInt(Resenia::getCalificacion).average().orElse(0);
        return new ResumenCalificacionesDTO(
                Math.round(promedio * 10.0) / 10.0,
                resenias.size(),
                contar(resenias, CategoriaResenia.FELICITACION),
                contar(resenias, CategoriaResenia.MEJORA),
                contar(resenias, CategoriaResenia.CRITICA),
                desglose);
    }

    private static long contar(List<Resenia> resenias, CategoriaResenia categoria) {
        return resenias.stream().filter(r -> r.getCategoria() == categoria).count();
    }

    private ReseniaResponseDTO respuesta(Resenia r) {
        Usuario cliente = r.getUsuario();
        boolean compraVerificada = pedidoRepository.existsByUsuario_IdUsuarioAndItems_Item_IdItem(
                cliente.getIdUsuario(), r.getItem().getIdItem());
        return ReseniaResponseDTO.from(r, ubicacionService.nombres(cliente.getIdComuna()).comuna(), compraVerificada);
    }

    private Resenia resenia(Long idResenia) {
        return reseniaRepository.findById(idResenia)
                .orElseThrow(() -> NegocioException.noEncontrado("No existe la reseña " + idResenia));
    }

    private Usuario usuario(Long idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> NegocioException.noEncontrado("No existe el usuario " + idUsuario));
    }

    private static String textoOpcional(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }
}
