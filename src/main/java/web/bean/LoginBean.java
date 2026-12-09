package web.bean;

import java.io.Serializable;
import java.util.Date;

import businessLogic.BLFacade;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import modelo.JPAUtil;
import modelo.dominio.Seller;
import modelo.dominio.Usuario;

@Named("login")
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private SessionBean sessionBean;

    private String nombre;
    private String password;
    private Date fecha;
    private boolean logueado = false;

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
            if (sessionBean != null) {
                sessionBean.setCurrentUser(usuario);
                Seller seller = obtenerOcrearSeller(usuario);
                if (seller != null) {
                    sessionBean.setCurrentSeller(seller);
                }
            }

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

    private Seller obtenerOcrearSeller(Usuario usuario) {
        if (usuario == null || usuario.getCorreo() == null || usuario.getCorreo().isBlank()) {
            return null;
        }

        String email = usuario.getCorreo().trim();
        EntityManager em = JPAUtil.getEntityManager();

        try {
            Seller seller = em.find(Seller.class, email);
            if (seller != null) {
                seller.getSales().size();
                return seller;
            }

            em.getTransaction().begin();
            String nombreSeller = (usuario.getNombre() != null && !usuario.getNombre().isBlank())
                    ? usuario.getNombre().trim()
                    : email;
            Seller nuevoSeller = new Seller(email, nombreSeller);
            em.persist(nuevoSeller);
            em.getTransaction().commit();

            return nuevoSeller;

        } catch (Exception ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            ex.printStackTrace();
            return null;
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    public String cerrarSesion() {
        if (sessionBean != null) {
            sessionBean.logout();
        }
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        logueado = false;
        nombre = null;
        password = null;
        fecha = null;
        return "Login?faces-redirect=true";
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public boolean isLogueado() { return logueado; }
}
