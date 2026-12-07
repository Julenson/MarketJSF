package web.bean;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;
import modelo.JPAUtil;
import modelo.dominio.Sale;
import modelo.dominio.Seller;

@Named
@ViewScoped
public class MyProductsBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	private SessionBean sessionBean;

	private List<Sale> mySales;

	@PostConstruct
	public void init() {
		if (sessionBean == null || sessionBean.getCurrentSeller() == null) {
			this.mySales = Collections.emptyList();
			return;
		}

		String email = sessionBean.getCurrentSeller().getEmail();
		if (email == null || email.isBlank()) {
			this.mySales = Collections.emptyList();
			return;
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			Seller sellerBD = em.find(Seller.class, email);
			if (sellerBD != null) {
				sellerBD.getSales().size();
				sessionBean.setCurrentSeller(sellerBD);
				this.mySales = sellerBD.getSales();
			} else {
				this.mySales = Collections.emptyList();
			}
		} finally {
			if (em.isOpen()) {
				em.close();
			}
		}
	}

	public List<Sale> getMySales() {
		return mySales;
	}

	public void setMySales(List<Sale> mySales) {
		this.mySales = mySales;
	}
}
