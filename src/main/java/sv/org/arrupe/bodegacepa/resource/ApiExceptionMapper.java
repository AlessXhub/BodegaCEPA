package sv.org.arrupe.bodegacepa.resource;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import sv.org.arrupe.bodegacepa.dto.ErrorResponse;

import java.time.LocalDateTime;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<Throwable> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable exception) {
        int estado = determinarEstado(exception);
        String mensaje = determinarMensaje(exception, estado);
        String ruta = uriInfo == null
                ? "/api"
                : uriInfo.getRequestUri().getPath();

        ErrorResponse error = new ErrorResponse(
                estado,
                mensaje,
                ruta,
                LocalDateTime.now()
        );

        return Response.status(estado)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }

    private int determinarEstado(Throwable exception) {
        if (exception instanceof ConstraintViolationException
                || exception instanceof BadRequestException) {
            return Response.Status.BAD_REQUEST.getStatusCode();
        }
        if (exception instanceof NotFoundException) {
            return Response.Status.NOT_FOUND.getStatusCode();
        }
        if (exception instanceof WebApplicationException webException) {
            return webException.getResponse().getStatus();
        }
        return Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
    }

    private String determinarMensaje(Throwable exception, int estado) {
        if (estado == Response.Status.INTERNAL_SERVER_ERROR.getStatusCode()) {
            return "Ocurrió un error interno al procesar la solicitud.";
        }

        String mensaje = exception.getMessage();
        return mensaje == null || mensaje.isBlank()
                ? "La solicitud no pudo procesarse."
                : mensaje;
    }
}
