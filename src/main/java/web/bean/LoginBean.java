package web.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import businessLogic.BLFacade;
import modelo.dominio.Usuario;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.AjaxBehaviorEvent;
import jakarta.inject.Named;

@Named("login")
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombre;
    private String password;
    private Date fecha;
    private TipoUsuario tipo;
    private boolean logueado = false;

    private static final List<TipoUsuario> tipos = new ArrayList<>();

    static {
        tipos.add(new TipoUsuario(1, "estudiante"));
        tipos.add(new TipoUsuario(2, "profesor"));
    }

    public String comprobar() {
        FacesContext context = FacesContext.getCurrentInstance();

        if (nombre == null || nombre.isBlank()
                || password == null || password.isBlank()) {
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "Debes introducir nombre y contraseña.", null));
            return null;
        }

        try {
            BLFacade bl = FacadeBean.getBussinesLogic();
            Usuario usuario = bl.loginUsuario(nombre.trim(), password);

            if (usuario == null) {
                context.addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_ERROR,
                        "Nombre de usuario o contraseña incorrectos.", null));
                return null;
            }

            logueado = true;
            context.getExternalContext().getSessionMap()
                    .put("usuarioNombre", usuario.getNombre());
            context.getExternalContext().getSessionMap()
                    .put("usuarioCorreo", usuario.getCorreo());
            context.getExternalContext().getSessionMap()
                    .put("usuarioTipo", usuario.getTipo());

            return "index?faces-redirect=true";

        } catch (Exception ex) {
            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "No se ha podido comprobar el usuario. Revisa la conexión con la base de datos.", null));
            ex.printStackTrace();
            return null;
        }
    }

    public String cerrarSesion() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        logueado = false;
        nombre = null;
        password = null;
        tipo = null;
        fecha = null;
        return "Login?faces-redirect=true";
    }

    public static TipoUsuario getObject(String tipo) {
        if (tipo == null) {
            return null;
        }
        for (TipoUsuario t : tipos) {
            if (tipo.equals(t.getTipoUsu())) {
                return t;
            }
        }
        return null;
    }

    public void listener(AjaxBehaviorEvent event) {
        String mensaje = tipo != null
                ? "El tipo del usuario: " + tipo.getCodigo() + "/" + tipo.getTipoUsu()
                : "No se ha seleccionado ningún tipo de usuario.";
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(mensaje));
    }

    public void notificarSeleccion() {
        String mensaje = tipo != null
                ? "Tipo seleccionado: " + tipo.getCodigo() + "/" + tipo.getTipoUsu()
                : "No se ha seleccionado ningún tipo de usuario.";
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(mensaje));
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public TipoUsuario getTipo() { return tipo; }
    public void setTipo(TipoUsuario tipo) { this.tipo = tipo; }
    public List<TipoUsuario> getTipos() { return tipos; }
    public boolean isLogueado() { return logueado; }
}
