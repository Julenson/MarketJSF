package web.bean;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import modelo.dominio.Sale;

@Named
@ViewScoped
public class MyProductsBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	private SessionBean sessionBean;

	private List<Sale> mySales;

	@PostConstruct
	public void init() {
		if (sessionBean != null && sessionBean.isLoggedIn() && sessionBean.getCurrentSeller().getSales() != null) {
			this.mySales = sessionBean.getCurrentSeller().getSales();
		} else {
			this.mySales = Collections.emptyList();
		}
	}

	public List<Sale> getMySales() {
		return mySales;
	}

	public void setMySales(List<Sale> mySales) {
		this.mySales = mySales;
	}
}
