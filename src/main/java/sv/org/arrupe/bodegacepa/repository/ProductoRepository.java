package sv.org.arrupe.bodegacepa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sv.org.arrupe.bodegacepa.model.Producto;
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
}
