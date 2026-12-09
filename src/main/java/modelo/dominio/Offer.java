package modelo.dominio;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
public class Offer implements Serializable {

	private static final long serialVersionUID = 1L;

	public enum Status {
		PENDING,
		RESERVED,
		REJECTED
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false)
	private float amount;

	@Temporal(TemporalType.DATE)
	@Column(nullable = false)
	private Date offerDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Status status;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "buyer_email", nullable = false)
	private Seller buyer;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "sale_number", nullable = false)
	private Sale sale;

	public Offer() {
		super();
		this.offerDate = new Date();
		this.status = Status.PENDING;
	}

	public Offer(float amount, Date offerDate, Seller buyer, Sale sale) {
		super();
		this.amount = amount;
		this.offerDate = offerDate;
		this.buyer = buyer;
		this.sale = sale;
		this.status = Status.PENDING;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public float getAmount() {
		return amount;
	}

	public void setAmount(float amount) {
		this.amount = amount;
	}

	public Date getOfferDate() {
		return offerDate;
	}

	public void setOfferDate(Date offerDate) {
		this.offerDate = offerDate;
	}

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

	public Seller getBuyer() {
		return buyer;
	}

	public void setBuyer(Seller buyer) {
		this.buyer = buyer;
	}

	public Sale getSale() {
		return sale;
	}

	public void setSale(Sale sale) {
		this.sale = sale;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof Offer)) {
			return false;
		}
		Offer other = (Offer) obj;
		return Objects.equals(id, other.id);
	}
}
