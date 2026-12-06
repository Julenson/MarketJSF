package businessLogic;

import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import javax.imageio.ImageIO;

import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import modelo.dominio.Sale;
import modelo.dominio.Usuario;
import principal.HibernateDataAccess;

public class BLFacadeImplementation implements BLFacade {
	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";
	HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		this.dbManager = new HibernateDataAccess();
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		this.dbManager = (da != null) ? da : new HibernateDataAccess();
	}

	@Override
	public Usuario registrarUsuario(String nombre, String correo, String password, String tipo) {
		return dbManager.createAndStoreUsuario(nombre, password, tipo);
	}

	@Override
	public Usuario loginUsuario(String nombre, String password) {
		Usuario u = dbManager.findUsuarioByNombre(nombre);
		if (u != null && u.getPassword() != null && u.getPassword().equals(password)) {
			return u;
		}
		return null;
	}

	@Override
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		return dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
	}

	@Override
	public List<Sale> getSales(String desc) {
		return dbManager.getSales(desc);
	}

	@Override
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		return dbManager.getPublishedSales(desc, pubDate);
	}

	public Image downloadImage(String imageName) {
		File image = new File(basePath + imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}
}
