package sv.org.arrupe.bodegacepa.managedbean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import org.springframework.beans.factory.annotation.Autowired;
import sv.org.arrupe.bodegacepa.model.Producto;
import sv.org.arrupe.bodegacepa.service.ProductoService;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import java.io.Serializable;
import java.util.List;

@Named("productoBean")
@ViewScoped
public class ProductoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private ProductoService productoService;

    private List<Producto> productos;
    private Producto producto;

    @PostConstruct
    public void iniciar() {
        producto = new Producto();
        cargarProductos();
    }

    public void cargarProductos() {
        productos = productoService.listar();
    }

    public void nuevo() {
        producto = new Producto();
    }

    public void seleccionar(Producto productoSeleccionado) {
        producto = new Producto(
                productoSeleccionado.getId(),
                productoSeleccionado.getNombre(),
                productoSeleccionado.getCategoria(),
                productoSeleccionado.getPrecio(),
                productoSeleccionado.getImagen(),
                productoSeleccionado.getTipoImagen()
        );
    }

    public void guardar() {
        try {
            boolean esNuevo = producto.getId() == null;

            if (esNuevo) {
                productoService.agregar(producto);

                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Producto agregado",
                        "El producto fue registrado correctamente."
                );

            } else {
                productoService.editar(producto);

                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Producto actualizado",
                        "Los datos fueron modificados correctamente."
                );
            }

            cargarProductos();
            producto = new Producto();
        } catch (RuntimeException ex) {
            FacesContext.getCurrentInstance().validationFailed();
            mostrarMensaje(
                    FacesMessage.SEVERITY_ERROR,
                    "No fue posible guardar",
                    "Revisa los datos e inténtalo nuevamente."
            );
        }
    }

    public void eliminar(Producto productoSeleccionado) {

        if (productoSeleccionado != null
                && productoSeleccionado.getId() != null) {

            try {
                productoService.eliminar(productoSeleccionado.getId());
                cargarProductos();

                mostrarMensaje(
                        FacesMessage.SEVERITY_INFO,
                        "Producto eliminado",
                        "El producto fue eliminado correctamente."
                );
            } catch (RuntimeException ex) {
                mostrarMensaje(
                        FacesMessage.SEVERITY_ERROR,
                        "No fue posible eliminar",
                        "El producto no pudo eliminarse. Inténtalo nuevamente."
                );
            }
        }
    }

    private void mostrarMensaje(
            FacesMessage.Severity tipo,
            String titulo,
            String detalle) {

        FacesContext.getCurrentInstance().addMessage(
                null,
                new FacesMessage(tipo, titulo, detalle)
        );
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public void setProductos(List<Producto> productos) {
        this.productos = productos;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public int getTotalProductos() {
        return productos == null ? 0 : productos.size();
    }

    public long getTotalCategorias() {
        if (productos == null) {
            return 0;
        }

        return productos.stream()
                .map(Producto::getCategoria)
                .filter(categoria -> categoria != null && !categoria.isBlank())
                .map(categoria -> categoria.trim().toLowerCase())
                .distinct()
                .count();
    }

    public double getPrecioPromedio() {
        if (productos == null || productos.isEmpty()) {
            return 0;
        }

        return productos.stream()
                .mapToDouble(Producto::getPrecio)
                .average()
                .orElse(0);
    }

    public long getProductosConImagen() {
        if (productos == null) {
            return 0;
        }

        return productos.stream()
                .filter(item -> item.getImagen() != null && item.getImagen().length > 0)
                .count();
    }

    public void cargarImagen(FileUploadEvent event) {

        UploadedFile archivo = event.getFile();

        if (archivo != null && archivo.getContent() != null) {

            producto.setImagen(archivo.getContent());
            producto.setTipoImagen(archivo.getContentType());

            mostrarMensaje(
                    FacesMessage.SEVERITY_INFO,
                    "Imagen cargada",
                    "La imagen fue seleccionada correctamente."
            );
        }
    }

    public void quitarImagen() {
        producto.setImagen(null);
        producto.setTipoImagen(null);
        mostrarMensaje(
                FacesMessage.SEVERITY_INFO,
                "Imagen retirada",
                "La imagen se quitará al guardar el producto."
        );
    }
}
