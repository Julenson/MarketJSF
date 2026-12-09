package web.bean;

import java.io.Serializable;
import java.util.List;

import businessLogic.BLFacade;
import businessLogic.BLFacadeImplementation;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import modelo.dominio.Offer;
import modelo.dominio.Sale;

@Named("offerBean")
@ViewScoped
public class OfferBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	private SessionBean sessionBean;

	private BLFacade facade;

	private Integer selectedSaleNumber;
	private float offerAmount;
	private List<Offer> receivedOffers;
	private List<Offer> sentOffers;

	@PostConstruct
	public void init() {
		this.facade = new BLFacadeImplementation();
		reloadOffers();
	}

	public void reloadOffers() {
		String email = getCurrentUserEmail();
		if (email != null && facade != null) {
			receivedOffers = facade.getReceivedOffers(email);
			sentOffers = facade.getSentOffers(email);
		} else {
			receivedOffers = List.of();
			sentOffers = List.of();
		}
	}

	public void prepareOffer(Sale sale) {
		if (sale != null) {
			this.selectedSaleNumber = sale.getSaleNumber();
			this.offerAmount = sale.getPrice();
		}
	}

	public void submitOffer() {
		String email = getCurrentUserEmail();
		if (email == null) {
			addMessage(FacesMessage.SEVERITY_WARN, "Debes iniciar sesión para hacer una oferta.");
			return;
		}
		try {
			facade.createOffer(selectedSaleNumber, email, offerAmount);
			reloadOffers();
			addMessage(FacesMessage.SEVERITY_INFO, "Oferta enviada correctamente.");
		} catch (RuntimeException ex) {
			addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
		}
	}

	public void reserveOffer(Offer offer) {
		if (offer == null) {
			return;
		}
		try {
			facade.reserveOffer(offer.getId());
			reloadOffers();
			addMessage(FacesMessage.SEVERITY_INFO, "Oferta aceptada y producto reservado.");
		} catch (RuntimeException ex) {
			addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
		}
	}

	public void rejectOffer(Offer offer) {
		if (offer == null) {
			return;
		}
		try {
			facade.rejectOffer(offer.getId());
			reloadOffers();
			addMessage(FacesMessage.SEVERITY_INFO, "Oferta rechazada.");
		} catch (RuntimeException ex) {
			addMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage());
		}
	}

	private String getCurrentUserEmail() {
		if (sessionBean == null) {
			return null;
		}
		if (sessionBean.getCurrentSeller() != null && sessionBean.getCurrentSeller().getEmail() != null) {
			return sessionBean.getCurrentSeller().getEmail();
		}
		if (sessionBean.getCurrentUser() != null && sessionBean.getCurrentUser().getCorreo() != null) {
			return sessionBean.getCurrentUser().getCorreo();
		}
		return null;
	}

	private void addMessage(FacesMessage.Severity severity, String detail) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, detail, detail));
	}

	public Integer getSelectedSaleNumber() {
		return selectedSaleNumber;
	}

	public void setSelectedSaleNumber(Integer selectedSaleNumber) {
		this.selectedSaleNumber = selectedSaleNumber;
	}

	public float getOfferAmount() {
		return offerAmount;
	}

	public void setOfferAmount(float offerAmount) {
		this.offerAmount = offerAmount;
	}

	public List<Offer> getReceivedOffers() {
		return receivedOffers;
	}

	public List<Offer> getSentOffers() {
		return sentOffers;
	}
}
