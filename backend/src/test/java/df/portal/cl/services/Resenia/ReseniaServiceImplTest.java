package df.portal.cl.services.Resenia;

import df.portal.cl.dto.resenias.CrearReseniaDTO;
import df.portal.cl.dto.resenias.RegistrarAccionMejoraDTO;
import df.portal.cl.dto.resenias.ReseniaResponseDTO;
import df.portal.cl.dto.resenias.ResumenCalificacionesDTO;
import df.portal.cl.model.productos.ItemTienda;
import df.portal.cl.model.productos.TipoItemTienda;
import df.portal.cl.model.resenias.CategoriaResenia;
import df.portal.cl.model.resenias.EstadoResenia;
import df.portal.cl.model.resenias.Resenia;
import df.portal.cl.model.usuarios.RolUsuario;
import df.portal.cl.model.usuarios.Usuario;
import df.portal.cl.repository.PedidoRepository;
import df.portal.cl.repository.ReseniaRepository;
import df.portal.cl.repository.UsuarioRepository;
import df.portal.cl.services.Product.ItemTiendaService;
import df.portal.cl.services.Product.ItemVendible;
import df.portal.cl.services.Product.ProductService;
import df.portal.cl.services.Ubicacion.UbicacionService;
import df.portal.cl.services.Ubicacion.UbicacionService.NombreUbicacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReseniaServiceImplTest {

    @Mock ReseniaRepository reseniaRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock PedidoRepository pedidoRepository;
    @Mock ProductService productService;
    @Mock ItemTiendaService itemTiendaService;
    @Mock UbicacionService ubicacionService;

    @InjectMocks ReseniaServiceImpl reseniaService;

    Usuario cliente;
    ItemTienda tablero;

    @BeforeEach
    void preparar() {
        cliente = Usuario.builder().idUsuario(1L).nombre("Andrea").apellidos("Rojas").idComuna(13123L)
                .rol(RolUsuario.ROLE_CLIENTE).activo(true).build();
        tablero = ItemTienda.builder().idItem(30L).tipo(TipoItemTienda.SERVICIO).idMicroservicio(2L)
                .codigo("SRV-TAB-02").nombre("Mantención de tablero").build();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productService.consultar(TipoItemTienda.SERVICIO, 2L)).thenReturn(new ItemVendible(
                TipoItemTienda.SERVICIO, 2L, "SRV-TAB-02", "Mantención de tablero", new BigDecimal("64990"), null, true));
        when(itemTiendaService.registrar(any())).thenReturn(tablero);
        when(ubicacionService.nombres(13123L)).thenReturn(new NombreUbicacion("Providencia", "Metropolitana"));
        when(reseniaRepository.save(any(Resenia.class))).thenAnswer(inv -> {
            Resenia r = inv.getArgument(0);
            r.setIdResenia(10L);
            return r;
        });
    }

    @Test
    @DisplayName("La reseña toma nombre y comuna de la cuenta, y el ítem de su microservicio")
    void crearTomaLosDatosDeLaCuentaYDelMicroservicio() {
        when(pedidoRepository.existsByUsuario_IdUsuarioAndItems_Item_IdItem(1L, 30L)).thenReturn(true);

        ReseniaResponseDTO response = reseniaService.crear(new CrearReseniaDTO(2L, TipoItemTienda.SERVICIO, 5,
                "Excelente", "Solucionó el cortocircuito en menos de 1 hora.", null), 1L);

        assertThat(response.idResenia()).isEqualTo(10L);
        assertThat(response.categoria()).isEqualTo(CategoriaResenia.FELICITACION);
        assertThat(response.nombreItem()).isEqualTo("Mantención de tablero");
        assertThat(response.nombreCliente()).isEqualTo("Andrea Rojas");
        assertThat(response.comuna()).isEqualTo("Providencia");
        assertThat(response.compraVerificada()).isTrue();
    }

    @Test
    @DisplayName("Sin pedido de ese ítem la compra no queda verificada")
    void sinPedidoNoEsCompraVerificada() {
        when(pedidoRepository.existsByUsuario_IdUsuarioAndItems_Item_IdItem(1L, 30L)).thenReturn(false);

        ReseniaResponseDTO response = reseniaService.crear(new CrearReseniaDTO(2L, TipoItemTienda.SERVICIO, 2,
                null, "Demoraron en llegar.", null), 1L);

        assertThat(response.categoria()).isEqualTo(CategoriaResenia.CRITICA);
        assertThat(response.compraVerificada()).isFalse();
    }

    @Test
    @DisplayName("El resumen calcula promedio, categorías y desglose de las reseñas publicadas")
    void resumenDeCalificaciones() {
        when(reseniaRepository.findByItem_TipoAndItem_IdMicroservicioAndEstadoOrderByFechaCreacionDesc(
                TipoItemTienda.SERVICIO, 2L, EstadoResenia.PUBLICADA)).thenReturn(List.of(
                resenia(5, CategoriaResenia.FELICITACION), resenia(5, CategoriaResenia.FELICITACION),
                resenia(3, CategoriaResenia.MEJORA)));

        ResumenCalificacionesDTO resumen = reseniaService.obtenerResumenCalificacionesPorItem(TipoItemTienda.SERVICIO, 2L);

        assertThat(resumen.promedioEstrellas()).isEqualTo(4.3);
        assertThat(resumen.totalResenias()).isEqualTo(3L);
        assertThat(resumen.totalFelicitaciones()).isEqualTo(2L);
        assertThat(resumen.totalMejoras()).isEqualTo(1L);
        assertThat(resumen.desglosePorEstrellas()).containsEntry(5, 2L).containsEntry(3, 1L).containsEntry(1, 0L);
    }

    @Test
    @DisplayName("El plan de mejora queda a nombre de quien lo registra")
    void registrarAccionMejora() {
        Usuario jefe = Usuario.builder().idUsuario(4L).nombre("Carlos").apellidos("Henríquez")
                .rol(RolUsuario.ROLE_JEFE_VENTAS).activo(true).build();
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(jefe));
        Resenia critica = resenia(2, CategoriaResenia.CRITICA);
        when(reseniaRepository.findById(5L)).thenReturn(Optional.of(critica));

        ReseniaResponseDTO response = reseniaService.registrarAccionMejora(5L,
                new RegistrarAccionMejoraDTO("Motos de respuesta rápida en el centro"), 4L);

        assertThat(response.planAccionMejora()).isEqualTo("Motos de respuesta rápida en el centro");
        assertThat(response.usuarioAccionMejora()).isEqualTo("Carlos Henríquez");
        assertThat(response.fechaAccionMejora()).isNotNull();
    }

    private Resenia resenia(int estrellas, CategoriaResenia categoria) {
        return Resenia.builder().item(tablero).usuario(cliente).calificacion(estrellas).categoria(categoria)
                .comentario("Comentario").estado(EstadoResenia.PUBLICADA).build();
    }
}
