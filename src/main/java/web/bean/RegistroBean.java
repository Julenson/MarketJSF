package web.bean;

import java.io.Serializable;

import businessLogic.BLFacade;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import modelo.dominio.Usuario;

@Named("registroBean")
@ViewScoped
public class RegistroBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private Usuario usuario = new Usuario();
	private String confirmarPassword;

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public String getConfirmarPassword() {
		return confirmarPassword;
	}

	public void setConfirmarPassword(String confirmarPassword) {
		this.confirmarPassword = confirmarPassword;
	}

	public String registrar() {
		FacesContext context = FacesContext.getCurrentInstance();

		if (usuario.getPassword() == null || !usuario.getPassword().equals(confirmarPassword)) {
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Las contraseñas no coinciden.", null));
			return null;
		}

		try {
			BLFacade bl = FacadeBean.getBussinesLogic();
			if (usuario.getTipo() == null || usuario.getTipo().isBlank()) {
				usuario.setTipo("usuario");
			}
			bl.registrarUsuario(usuario.getNombre(), usuario.getCorreo(), usuario.getPassword(), usuario.getTipo());
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Usuario registrado correctamente.", null));
			usuario = new Usuario();
			confirmarPassword = null;
			return "Login";
		} catch (Exception e) {
			context.addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "No se pudo registrar el usuario: " + e.getMessage(), null));
			return null;
		}
	}
}
