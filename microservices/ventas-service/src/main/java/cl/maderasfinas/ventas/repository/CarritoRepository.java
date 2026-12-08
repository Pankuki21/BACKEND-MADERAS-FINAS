package cl.maderasfinas.ventas.repository;

import cl.maderasfinas.ventas.model.Carrito;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarritoRepository extends JpaRepository<Carrito, Long> {
    Optional<Carrito> findByEmailIgnoreCase(String email);
}