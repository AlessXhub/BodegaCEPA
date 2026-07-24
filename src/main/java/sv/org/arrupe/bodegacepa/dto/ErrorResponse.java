package sv.org.arrupe.bodegacepa.dto;

import java.time.LocalDateTime;

public class ErrorResponse {

    private int estado;
    private String mensaje;
    private String ruta;
    private LocalDateTime fecha;

    public ErrorResponse() {
    }

    public ErrorResponse(
            int estado,
            String mensaje,
            String ruta,
            LocalDateTime fecha) {
        this.estado = estado;
        this.mensaje = mensaje;
        this.ruta = ruta;
        this.fecha = fecha;
    }

    public int getEstado() {
        return estado;
    }

    public void setEstado(int estado) {
        this.estado = estado;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
