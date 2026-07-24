package sv.org.arrupe.bodegacepa.resource;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import sv.org.arrupe.bodegacepa.dto.ProductoRequest;
import sv.org.arrupe.bodegacepa.dto.ProductoResponse;
import sv.org.arrupe.bodegacepa.model.Producto;
import sv.org.arrupe.bodegacepa.service.ProductoService;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductoResourceTest {

    private ProductoService productoService;
    private ProductoResource resource;

    @BeforeEach
    void configurar() {
        productoService = mock(ProductoService.class);
        Validator validator = Validation
                .buildDefaultValidatorFactory()
                .getValidator();
        resource = new ProductoResource(productoService, validator);
    }

    @Test
    void crearDevuelve201YNoExponeBlob() {
        ProductoRequest request = request("Marcador", "Papelería", 1.25);
        Producto guardado = new Producto(8, "Marcador", "Papelería", 1.25);
        when(productoService.agregar(any(Producto.class))).thenReturn(guardado);

        UriInfo uriInfo = mock(UriInfo.class);
        when(uriInfo.getAbsolutePathBuilder()).thenReturn(
                UriBuilder.fromUri("http://localhost:8081/api/productos")
        );

        Response response = resource.crear(request, uriInfo);
        ProductoResponse body = (ProductoResponse) response.getEntity();

        assertEquals(201, response.getStatus());
        assertEquals(
                "http://localhost:8081/api/productos/8",
                response.getLocation().toString()
        );
        assertFalse(body.isTieneImagen());
        assertEquals(null, body.getImagenUrl());
    }

    @Test
    void actualizarConservaLaImagenExistente() {
        byte[] imagen = new byte[]{1, 2, 3, 4};
        Producto existente = new Producto(
                3,
                "Anterior",
                "Categoría",
                10,
                imagen,
                "image/png"
        );
        when(productoService.buscarPorId(3)).thenReturn(existente);
        when(productoService.editar(any(Producto.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Response response = resource.actualizar(
                3,
                request("Actualizado", "Nueva categoría", 20)
        );

        ArgumentCaptor<Producto> captor =
                ArgumentCaptor.forClass(Producto.class);
        verify(productoService).editar(captor.capture());
        assertEquals(200, response.getStatus());
        assertArrayEquals(imagen, captor.getValue().getImagen());
        assertEquals("image/png", captor.getValue().getTipoImagen());
    }

    @Test
    void rechazaDatosInvalidosCon400() {
        ProductoRequest request = request("", "", 0);
        BadRequestException error = assertThrows(
                BadRequestException.class,
                () -> resource.crear(request, mock(UriInfo.class))
        );
        assertEquals(400, error.getResponse().getStatus());
    }

    @Test
    void devuelve404CuandoNoExisteElProducto() {
        when(productoService.buscarPorId(99)).thenReturn(null);
        NotFoundException error = assertThrows(
                NotFoundException.class,
                () -> resource.buscarPorId(99)
        );
        assertEquals(404, error.getResponse().getStatus());
    }

    private ProductoRequest request(
            String nombre,
            String categoria,
            double precio) {
        ProductoRequest request = new ProductoRequest();
        request.setNombre(nombre);
        request.setCategoria(categoria);
        request.setPrecio(precio);
        return request;
    }
}
