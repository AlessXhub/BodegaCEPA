package sv.org.arrupe.bodegacepa.auth;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class LoginFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String contextPath = httpRequest.getContextPath();
        String path = httpRequest.getRequestURI().substring(contextPath.length());

        if (esRutaPublica(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        boolean autenticado = session != null
                && session.getAttribute(LoginBean.USUARIO_LOGUEADO) != null;

        if (autenticado) {
            chain.doFilter(request, response);
            return;
        }

        httpResponse.sendRedirect(
                httpResponse.encodeRedirectURL(contextPath + "/login.xhtml")
        );
    }

    private boolean esRutaPublica(String path) {
        return path.equals("/login.xhtml")
                || path.startsWith("/jakarta.faces.resource/")
                || path.equals("/favicon.ico")
                || path.equals("/error")
                || path.startsWith("/error/")
                || path.equals("/api")
                || path.startsWith("/api/");
    }
}
