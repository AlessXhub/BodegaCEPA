package sv.org.arrupe.bodegacepa.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final String usuarioConfigurado;
    private final String claveConfigurada;

    public AuthService(
            @Value("${app.login.usuario}") String usuarioConfigurado,
            @Value("${app.login.clave}") String claveConfigurada) {
        this.usuarioConfigurado = usuarioConfigurado;
        this.claveConfigurada = claveConfigurada;
    }

    public boolean autenticar(String usuario, String clave) {
        return usuarioConfigurado.equals(usuario)
                && claveConfigurada.equals(clave);
    }
}
