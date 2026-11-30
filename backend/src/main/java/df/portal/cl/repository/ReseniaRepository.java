package df.portal.cl.repository;

import df.portal.cl.model.productos.TipoItemTienda;
import df.portal.cl.model.resenias.CategoriaResenia;
import df.portal.cl.model.resenias.EstadoResenia;
import df.portal.cl.model.resenias.Resenia;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReseniaRepository extends JpaRepository<Resenia, Long> {

    @EntityGraph(attributePaths = {"item", "usuario", "responsableMejora"})
    List<Resenia> findByItem_TipoAndItem_IdMicroservicioAndEstadoOrderByFechaCreacionDesc(
            TipoItemTienda tipo, Long idMicroservicio, EstadoResenia estado);

    @EntityGraph(attributePaths = {"item", "usuario", "responsableMejora"})
    List<Resenia> findByEstadoOrderByFechaCreacionDesc(EstadoResenia estado);

    @EntityGraph(attributePaths = {"item", "usuario", "responsableMejora"})
    List<Resenia> findByCategoriaOrderByFechaCreacionDesc(CategoriaResenia categoria);

    @EntityGraph(attributePaths = {"item", "usuario", "responsableMejora"})
    List<Resenia> findByCategoriaAndEstadoOrderByFechaCreacionDesc(CategoriaResenia categoria, EstadoResenia estado);

    @EntityGraph(attributePaths = {"item", "usuario", "responsableMejora"})
    List<Resenia> findAllByOrderByFechaCreacionDesc();
}
