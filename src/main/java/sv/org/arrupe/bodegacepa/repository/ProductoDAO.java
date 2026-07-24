package sv.org.arrupe.bodegacepa.repository;

import org.springframework.stereotype.Repository;
import sv.org.arrupe.bodegacepa.model.Producto;

import java.util.List;

@Repository
public class ProductoDAO {

    private final ProductoRepository productoRepository;

    public ProductoDAO(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto agregar(Producto producto) {
        return productoRepository.save(producto);
    }

    public Producto editar(Producto producto) {
        return productoRepository.save(producto);
    }

    public void eliminar(int id) {
        productoRepository.deleteById(id);
    }

    public Producto buscarPorId(int id) {
        return productoRepository.findById(id).orElse(null);
    }
}