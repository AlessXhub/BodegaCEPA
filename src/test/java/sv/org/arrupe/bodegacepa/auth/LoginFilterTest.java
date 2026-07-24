package sv.org.arrupe.bodegacepa.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginFilterTest {

    private LoginFilter filter;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private FilterChain chain;

    @BeforeEach
    void configurar() {
        filter = new LoginFilter();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        chain = mock(FilterChain.class);
        when(request.getContextPath()).thenReturn("");
    }

    @Test
    void redirigeUnaVistaProtegidaSinSesion() throws Exception {
        when(request.getRequestURI()).thenReturn("/index.xhtml");
        when(request.getSession(false)).thenReturn(null);
        when(response.encodeRedirectURL("/login.xhtml"))
                .thenReturn("/login.xhtml");

        filter.doFilter(request, response, chain);

        verify(response).sendRedirect("/login.xhtml");
        verify(chain, never()).doFilter(request, response);
    }

    @Test
    void permiteLaApiSinAutenticacion() throws Exception {
        when(request.getRequestURI()).thenReturn("/api/productos");

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verify(response, never()).sendRedirect("/login.xhtml");
    }

    @Test
    void permiteLaVistaCuandoExisteUsuarioLogueado() throws Exception {
        HttpSession session = mock(HttpSession.class);
        when(request.getRequestURI()).thenReturn("/index.xhtml");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(LoginBean.USUARIO_LOGUEADO))
                .thenReturn("admin");

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verify(response, never()).sendRedirect("/login.xhtml");
    }
}
