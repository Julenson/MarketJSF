package modelo.dominio;

import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Seller implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	private String email;
	private String name;

	@OneToMany(mappedBy = "seller", fetch = FetchType.EAGER, cascade = CascadeType.PERSIST)
	private List<Sale> sales = new ArrayList<>();

	public Seller() {
		super();
	}

	public Seller(String email, String name) {
		this.email = email;
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<Sale> getSales() {
		return sales;
	}

	public void setSales(List<Sale> sales) {
		this.sales = sales;
	}

	public Sale addSale(String title, String description, int status, float price, Date pubDate, File file) {
		Sale sale = new Sale(title, description, status, price, pubDate, file, this);
		sales.add(sale);
		return sale;
	}

	public boolean doesSaleExists(String title) {
		if (title == null) {
			return false;
		}
		for (Sale s : sales) {
			if (title.equals(s.getTitle())) {
				return true;
			}
		}
		return false;
	}

	@Override
	public String toString() {
		return email + ";" + name;
	}

	@Override
	public int hashCode() {
		return Objects.hash(email);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof Seller)) {
			return false;
		}
		Seller other = (Seller) obj;
		return Objects.equals(email, other.email);
	}
}
