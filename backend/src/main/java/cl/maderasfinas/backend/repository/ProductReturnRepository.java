package cl.maderasfinas.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;

import cl.maderasfinas.backend.model.ProductReturn;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductReturnRepository
    extends JpaRepository<ProductReturn, Long> {

    @EntityGraph(
        attributePaths = {
            "pedido",
            "articulos"
        }
    )
    List<ProductReturn>
        findAllByOrderByFechaRegistroDesc();

    @Override
    @EntityGraph(
        attributePaths = {
            "pedido",
            "articulos"
        }
    )
    Optional<ProductReturn> findById(Long id);

    @EntityGraph(
        attributePaths = {
            "pedido",
            "articulos"
        }
    )
    List<ProductReturn>
        findByPedido_IdOrderByFechaRegistroDesc(
            Long pedidoId
        );

    @EntityGraph(
        attributePaths = {
            "pedido",
            "articulos"
        }
    )
    Optional<ProductReturn>
        findByClaveIdempotencia(
            String claveIdempotencia
        );

    boolean existsByClaveIdempotencia(
        String claveIdempotencia
    );

    @EntityGraph(
        attributePaths = {
            "pedido",
            "articulos"
        }
    )
    List<ProductReturn>
        findByFechaRegistroGreaterThanEqualAndFechaRegistroLessThanOrderByFechaRegistroDesc(
            Instant desde,
            Instant hastaExclusivo
        );

    long countByPedido_Id(
        Long pedidoId
    );
}
