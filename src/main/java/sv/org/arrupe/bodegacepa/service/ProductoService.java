package sv.org.arrupe.bodegacepa.service;

import org.springframework.stereotype.Service;
import sv.org.arrupe.bodegacepa.model.Producto;
import sv.org.arrupe.bodegacepa.repository.ProductoDAO;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoDAO productoDAO;

    public ProductoService(ProductoDAO productoDAO) {
        this.productoDAO = productoDAO;
    }

    public List<Producto> listar() {
        return productoDAO.listar();
    }

    public Producto agregar(Producto producto) {
        return productoDAO.agregar(producto);
    }

    public Producto editar(Producto producto) {
        return productoDAO.editar(producto);
    }

    public void eliminar(int id) {
        productoDAO.eliminar(id);
    }

    public Producto buscarPorId(int id) {
        return productoDAO.buscarPorId(id);
    }
}