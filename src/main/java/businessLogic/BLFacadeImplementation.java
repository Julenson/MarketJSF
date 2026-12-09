package businessLogic;

import java.awt.Image;
import java.io.File;
import java.util.Date;
import java.util.List;

import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import modelo.dominio.Offer;
import modelo.dominio.Sale;
import modelo.dominio.Usuario;
import principal.HibernateDataAccess;

public class BLFacadeImplementation implements BLFacade {

	private final HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		this(new HibernateDataAccess());
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		this.dbManager = da != null
				? da
				: new HibernateDataAccess();
	}

	@Override
	public Usuario registrarUsuario(String nombre, String correo,
	                                String password, String tipo) {

		return dbManager.createAndStoreUsuario(
				nombre, correo, password, tipo);
	}

	@Override
	public Usuario loginUsuario(String nombre, String password) {

		if (nombre == null || password == null) {
			return null;
		}

		Usuario usuario = dbManager.findUsuarioByNombre(nombre);

		if (usuario != null
				&& usuario.getPassword() != null
				&& usuario.getPassword().equals(password)) {

			return usuario;
		}

		return null;
	}

	@Override
	public Sale createSale(String title, String description,
	                       int status, float price,
	                       Date pubDate, String sellerEmail,
	                       File file)
			throws ParamNullException,
			       MustBeLaterThanTodayException,
			       SaleAlreadyExistException {

		return dbManager.createSale(
				title,
				description,
				status,
				price,
				pubDate,
				sellerEmail,
				file
		);
	}

	@Override
	public List<Sale> getSales(String desc) {
		return dbManager.getSales(desc);
	}

	@Override
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		return dbManager.getPublishedSales(desc, pubDate);
	}

	@Override
	public Offer createOffer(Integer saleNumber, String buyerEmail, float amount) {
		return dbManager.createOffer(saleNumber, buyerEmail, amount);
	}

	@Override
	public List<Offer> getReceivedOffers(String sellerEmail) {
		return dbManager.getReceivedOffers(sellerEmail);
	}

	@Override
	public List<Offer> getSentOffers(String buyerEmail) {
		return dbManager.getSentOffers(buyerEmail);
	}

	@Override
	public void reserveOffer(Integer offerId) {
		dbManager.reserveOffer(offerId);
	}

	@Override
	public void rejectOffer(Integer offerId) {
		dbManager.rejectOffer(offerId);
	}

	@Override
	public Image downloadImage(String imageName) {
		return dbManager.getFile(imageName);
	}
}
