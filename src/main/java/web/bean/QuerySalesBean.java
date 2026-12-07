package web.bean;

import java.io.Serializable;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import businessLogic.BLFacade;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import modelo.dominio.Sale;

@Named("querysales")
@ViewScoped
public class QuerySalesBean implements Serializable {

	private static final long serialVersionUID = 1L;

	@Inject
	private IndexBean index;

	private String desc = "";
	private List<Sale> sales = Collections.emptyList();

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public List<Sale> getSales() {
		return sales;
	}

	public void setSales(List<Sale> sales) {
		this.sales = sales;
	}

	public void searchSales() {
		BLFacade bl = FacadeBean.getBussinesLogic();
		String filtro = (desc == null) ? "" : desc.trim();
		sales = bl.getPublishedSales(filtro, new Date());
		if (sales == null) {
			sales = Collections.emptyList();
		}
		if (sales.isEmpty()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO,
							"No se encontraron productos.", null));
		}
	}
}
