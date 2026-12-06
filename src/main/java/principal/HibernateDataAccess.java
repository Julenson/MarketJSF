package principal;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;

import javax.imageio.ImageIO;

import configuration.UtilDate;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import modelo.JPAUtil;
import modelo.dominio.Sale;
import modelo.dominio.Seller;
import modelo.dominio.Usuario;

public class HibernateDataAccess {
	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public Usuario createAndStoreUsuario(String nombre, String password, String tipo) {
		EntityManager em = JPAUtil.getEntityManager();
		Usuario u = new Usuario();
		try {
			em.getTransaction().begin();
			u.setNombre(nombre);
			u.setPassword(password);
			u.setTipo(tipo);
			em.persist(u);
			em.getTransaction().commit();
			return u;
		} catch (Exception ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
	}

	public Usuario findUsuarioByNombre(String nombre) {
		if (nombre == null) {
			return null;
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Usuario> q = em.createQuery(
					"SELECT u FROM Usuario u WHERE u.nombre = :nombre", Usuario.class);
			q.setParameter("nombre", nombre);
			List<Usuario> resultados = q.getResultList();
			return resultados.isEmpty() ? null : resultados.get(0);
		} finally {
			em.close();
		}
	}

	public boolean deleteUsuario(String usuario) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Usuario u = em.find(Usuario.class, usuario);
			if (u == null) {
				System.out.println("Error: el usuario no existe: " + usuario);
				em.getTransaction().rollback();
				return false;
			}
			em.remove(u);
			em.getTransaction().commit();
			return true;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			System.out.println("Error: " + e.toString());
			return false;
		} finally {
			em.close();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		if (title == null || description == null || pubDate == null || sellerEmail == null) {
			throw new ParamNullException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ParamNullException"));
		}
		if (pubDate.before(UtilDate.trim(new Date()))) {
			throw new MustBeLaterThanTodayException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorSaleMustBeLaterThanToday"));
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Seller seller = em.find(Seller.class, sellerEmail);
			if (seller.doesSaleExists(title)) {
				em.getTransaction().commit();
				throw new SaleAlreadyExistException(ResourceBundle.getBundle("Etiquetas").getString("DataAccess.SaleAlreadyExist"));
			}
			Sale s = seller.addSale(title, description, status, price, pubDate, file);

			em.persist(s);
			em.getTransaction().commit();
			return s;
		} catch (SaleAlreadyExistException e) {
			throw e;
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			return null;
		} finally {
			em.close();
		}
	}

	public List<Sale> getSales(String desc) {
		EntityManager em = JPAUtil.getEntityManager();
		List<Sale> res = new ArrayList<Sale>();

		try {
			em.getTransaction().begin();
			TypedQuery<Sale> q = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc", Sale.class);
			q.setParameter("desc", "%" + desc + "%");
			List<Sale> sales = q.getResultList();
			for (Sale sale : sales) {
				res.add(sale);
			}
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
		} finally {
			em.close();
		}
		return res;
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		EntityManager em = JPAUtil.getEntityManager();
		List<Sale> res = new ArrayList<Sale>();

		try {
			em.getTransaction().begin();
			TypedQuery<Sale> q = em.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :pubDate", Sale.class);
			q.setParameter("desc", "%" + desc + "%");
			q.setParameter("pubDate", pubDate);
			List<Sale> sales = q.getResultList();
			for (Sale sale : sales) {
				res.add(sale);
			}
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
		} finally {
			em.close();
		}
		return res;
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {
		}
		return targetImg;
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		System.out.println("rescale " + originalImage);
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}
}
