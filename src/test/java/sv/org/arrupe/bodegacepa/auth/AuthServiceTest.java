package sv.org.arrupe.bodegacepa.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private final AuthService authService =
            new AuthService("admin", "cepa123");

    @Test
    void aceptaLasCredencialesConfiguradas() {
        assertTrue(authService.autenticar("admin", "cepa123"));
    }

    @Test
    void rechazaUsuarioOClaveIncorrectos() {
        assertFalse(authService.autenticar("otro", "cepa123"));
        assertFalse(authService.autenticar("admin", "incorrecta"));
        assertFalse(authService.autenticar(null, null));
    }
}
