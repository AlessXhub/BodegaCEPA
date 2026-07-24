package sv.org.arrupe.bodegacepa.auth;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.Serializable;

@Named("loginBean")
@jakarta.enterprise.context.SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;
    public static final String USUARIO_LOGUEADO = "usuarioLogueado";

    @Autowired
    private transient AuthService authService;

    private String usuario;
    private String clave;
    private String mensaje;

    public String iniciarSesion() {
        FacesContext facesContext = FacesContext.getCurrentInstance();

        if (authService.autenticar(usuario, clave)) {
            ExternalContext externalContext = facesContext.getExternalContext();
            HttpSession session = (HttpSession) externalContext.getSession(true);
            session.setAttribute(USUARIO_LOGUEADO, usuario);
            clave = null;
            mensaje = null;
            return "/index.xhtml?faces-redirect=true";
        }

        mensaje = "Usuario o contraseña incorrectos.";
        clave = null;
        facesContext.addMessage(
                null,
                new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        "No fue posible iniciar sesión",
                        mensaje
                )
        );
        facesContext.validationFailed();
        return null;
    }

    public String cerrarSesion() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        HttpSession session = (HttpSession) facesContext
                .getExternalContext()
                .getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "/login.xhtml?faces-redirect=true";
    }

    public boolean isAutenticado() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (facesContext == null) {
            return false;
        }

        HttpSession session = (HttpSession) facesContext
                .getExternalContext()
                .getSession(false);
        return session != null
                && session.getAttribute(USUARIO_LOGUEADO) != null;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
