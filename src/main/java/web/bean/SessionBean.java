package beans;

import java.io.Serializable;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import modelo.dominio.Seller;

@Named
@SessionScoped
public class SessionBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private Seller currentSeller;

	public Seller getCurrentSeller() {
		return currentSeller;
	}

	public void setCurrentSeller(Seller currentSeller) {
		this.currentSeller = currentSeller;
	}

	public boolean isLoggedIn() {
		return currentSeller != null;
	}

	public String goToMyProducts() {
		if (!isLoggedIn()) {
			return "Login?faces-redirect=true";
		}
		return "myProducts?faces-redirect=true";
	}

	public String logout() {
		this.currentSeller = null;
		return "index?faces-redirect=true";
	}
}
