package df.portal.cl.model.resenias;

import df.portal.cl.model.productos.ItemTienda;
import df.portal.cl.model.productos.TipoItemTienda;
import df.portal.cl.model.usuarios.RolUsuario;
import df.portal.cl.model.usuarios.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReseniaTest {

    @Test
    @DisplayName("Debe inferir CategoriaResenia automáticamente según las estrellas")
    void debeInferirCategoriaSegunEstrellas() {
        assertThat(CategoriaResenia.inferirPorEstrellas(5)).isEqualTo(CategoriaResenia.FELICITACION);
        assertThat(CategoriaResenia.inferirPorEstrellas(4)).isEqualTo(CategoriaResenia.FELICITACION);
        assertThat(CategoriaResenia.inferirPorEstrellas(3)).isEqualTo(CategoriaResenia.MEJORA);
        assertThat(CategoriaResenia.inferirPorEstrellas(2)).isEqualTo(CategoriaResenia.CRITICA);
        assertThat(CategoriaResenia.inferirPorEstrellas(1)).isEqualTo(CategoriaResenia.CRITICA);
    }

    @Test
    @DisplayName("Debe registrar oportunidad de mejora operacional y fecha")
    void debeRegistrarMejoraOperacional() {
        Usuario jefe = Usuario.builder().idUsuario(4L).nombre("Carlos").apellidos("Henríquez")
                .rol(RolUsuario.ROLE_JEFE_VENTAS).build();
        Resenia resenia = Resenia.builder()
                .item(ItemTienda.builder().tipo(TipoItemTienda.SERVICIO).idMicroservicio(2L)
                        .nombre("Mantención Tablero TDA").build())
                .calificacion(2)
                .comentario("Demoraron mucho en llegar")
                .categoria(CategoriaResenia.CRITICA)
                .estado(EstadoResenia.PUBLICADA)
                .build();

        assertThat(resenia.getPlanAccionMejora()).isNull();

        resenia.registrarMejora("Asignar cuadrilla de zona poniente para Maipú con seguimiento GPS", jefe);

        assertThat(resenia.getPlanAccionMejora())
                .isEqualTo("Asignar cuadrilla de zona poniente para Maipú con seguimiento GPS");
        assertThat(resenia.getResponsableMejora().getNombreCompleto()).isEqualTo("Carlos Henríquez");
        assertThat(resenia.getFechaAccionMejora()).isNotNull();
    }
}

