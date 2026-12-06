package businessLogic;

import java.awt.Image;
import java.io.File;
import java.util.Date;
import java.util.List;

import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import modelo.dominio.Sale;
import modelo.dominio.Usuario;

public interface BLFacade {
	
	Usuario registrarUsuario(String nombre, String correo, String password, String tipo);

	Usuario loginUsuario(String nombre, String password);

	/**
	 * This method creates/adds a product to a seller
	 * 
	 * @param title of the product
	 * @param description of the product
	 * @param status 
	 * @param selling price
	 * @param category of a product
	 * @param publicationDate
	 * @return Sale
	 * @throws SaleAlreadyExistException 
	 * @throws MustBeLaterThanTodayException 
	 * @throws ParamNullException 
	 */
     
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail, File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException ;
	
	
	/**
	 * This method retrieves the products that contain desc
	 * 
	 * @param desc the text to search
	 * @return collection of sales that contain desc 
	 */
	public List<Sale> getSales(String desc);
	
	/**
	 * 	 * This method retrieves the products that contain a desc text in a title and the publicationDate today or before
	 * 
	 * @param desc the text to search
	 * @param pubDate the date  of the publication date
	 * @return collection of sales that contain desc and published before pubDate
	 */
	public List<Sale> getPublishedSales(String desc, Date pubDate);

	
	/**
	 * This method calls the data access to initialize the database with some sellers and products.
	 * It is only invoked  when the option "initialize" is declared in the tag dataBaseOpenMode of resources/config.xml file
	 */	
	 
	
		
	 public Image downloadImage(String imageName);
	 
	

	
}
