package web.bean;

import java.io.Serializable;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import modelo.dominio.Seller;
import modelo.dominio.Usuario;

@Named
@SessionScoped
public class SessionBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private Usuario currentUser;
	private Seller currentSeller;

	public Usuario getCurrentUser() {
		return currentUser;
	}

	public void setCurrentUser(Usuario currentUser) {
		this.currentUser = currentUser;
	}

	public Seller getCurrentSeller() {
		return currentSeller;
	}

	public void setCurrentSeller(Seller currentSeller) {
		this.currentSeller = currentSeller;
	}

	public boolean isLoggedIn() {
		return currentUser != null || currentSeller != null;
	}

	public String goToMyProducts() {
		if (!isLoggedIn()) {
			return "Login?faces-redirect=true";
		}
		return "myProducts?faces-redirect=true";
	}

	public String logout() {
		this.currentUser = null;
		this.currentSeller = null;
		return "index?faces-redirect=true";
	}
}
