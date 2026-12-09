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

public interface BLFacade {

	Usuario registrarUsuario(String nombre, String correo, String password, String tipo);

	Usuario loginUsuario(String nombre, String password);

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException;

	public List<Sale> getSales(String desc);

	public List<Sale> getPublishedSales(String desc, Date pubDate);

	public Offer createOffer(Integer saleNumber, String buyerEmail, float amount);

	public List<Offer> getReceivedOffers(String sellerEmail);

	public List<Offer> getSentOffers(String buyerEmail);

	public void reserveOffer(Integer offerId);

	public void rejectOffer(Integer offerId);

	public Image downloadImage(String imageName);
}
