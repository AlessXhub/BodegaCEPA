package sv.org.arrupe.bodegacepa.resource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.springframework.stereotype.Component;
import sv.org.arrupe.bodegacepa.dto.ProductoRequest;
import sv.org.arrupe.bodegacepa.dto.ProductoResponse;
import sv.org.arrupe.bodegacepa.model.Producto;
import sv.org.arrupe.bodegacepa.service.ProductoService;

import java.net.URI;
import java.util.List;
import java.util.Set;

@Component
@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoResource {

    private final ProductoService productoService;
    private final Validator validator;

    public ProductoResource(
            ProductoService productoService,
            Validator validator) {
        this.productoService = productoService;
        this.validator = validator;
    }

    @GET
    public Response listar() {
        List<ProductoResponse> productos = productoService.listar()
                .stream()
                .map(this::transformar)
                .toList();
        return Response.ok(productos).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") int id) {
        Producto producto = obtenerProducto(id);
        return Response.ok(transformar(producto)).build();
    }

    @POST
    public Response crear(ProductoRequest request, @Context UriInfo uriInfo) {
        validar(request);

        Producto producto = new Producto();
        producto.setNombre(request.getNombre().trim());
        producto.setCategoria(request.getCategoria().trim());
        producto.setPrecio(request.getPrecio());

        Producto guardado = productoService.agregar(producto);
        URI ubicacion = uriInfo.getAbsolutePathBuilder()
                .path(String.valueOf(guardado.getId()))
                .build();

        return Response.created(ubicacion)
                .entity(transformar(guardado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(
            @PathParam("id") int id,
            ProductoRequest request) {
        Producto producto = obtenerProducto(id);
        validar(request);

        producto.setNombre(request.getNombre().trim());
        producto.setCategoria(request.getCategoria().trim());
        producto.setPrecio(request.getPrecio());

        Producto actualizado = productoService.editar(producto);
        return Response.ok(transformar(actualizado)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id) {
        obtenerProducto(id);
        productoService.eliminar(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/imagen")
    @Produces({"image/jpeg", "image/png", "image/webp"})
    public Response obtenerImagen(@PathParam("id") int id) {
        Producto producto = obtenerProducto(id);

        if (producto.getImagen() == null || producto.getImagen().length == 0) {
            throw new NotFoundException("El producto no posee una imagen.");
        }

        String tipoImagen = producto.getTipoImagen();
        if (tipoImagen == null || tipoImagen.isBlank()) {
            tipoImagen = MediaType.APPLICATION_OCTET_STREAM;
        }

        return Response.ok(producto.getImagen())
                .type(tipoImagen)
                .build();
    }

    private Producto obtenerProducto(int id) {
        if (id <= 0) {
            throw new BadRequestException("El ID debe ser mayor que cero.");
        }

        Producto producto = productoService.buscarPorId(id);
        if (producto == null) {
            throw new NotFoundException("No se encontró el producto con ID " + id + ".");
        }
        return producto;
    }

    private void validar(ProductoRequest request) {
        if (request == null) {
            throw new BadRequestException("El cuerpo de la solicitud es obligatorio.");
        }

        Set<ConstraintViolation<ProductoRequest>> violations =
                validator.validate(request);
        if (!violations.isEmpty()) {
            String mensaje = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .distinct()
                    .reduce((primero, siguiente) -> primero + " " + siguiente)
                    .orElse("Los datos enviados no son válidos.");
            throw new BadRequestException(mensaje);
        }
    }

    private ProductoResponse transformar(Producto producto) {
        boolean tieneImagen = producto.getImagen() != null
                && producto.getImagen().length > 0;
        String imagenUrl = tieneImagen
                ? "/api/productos/" + producto.getId() + "/imagen"
                : null;

        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getCategoria(),
                producto.getPrecio(),
                tieneImagen,
                imagenUrl
        );
    }
}
