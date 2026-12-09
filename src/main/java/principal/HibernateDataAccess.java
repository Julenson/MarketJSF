package principal;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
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
import modelo.dominio.Offer;
import modelo.dominio.Sale;
import modelo.dominio.Seller;
import modelo.dominio.Usuario;

public class HibernateDataAccess {

	private static final int BASE_SIZE = 160;
	private static final String BASE_PATH = "uploads" + File.separator;

	public Usuario createAndStoreUsuario(String nombre, String correo,
	                                     String password, String tipo) {
		if (nombre == null || nombre.isBlank() || correo == null || correo.isBlank()
				|| password == null || password.isBlank()) {
			throw new IllegalArgumentException("Nombre, correo y contraseña son obligatorios.");
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Long nombreExiste = em.createQuery(
					"SELECT COUNT(u) FROM Usuario u WHERE u.nombre = :nombre", Long.class)
					.setParameter("nombre", nombre.trim())
					.getSingleResult();

			Long correoExiste = em.createQuery(
					"SELECT COUNT(u) FROM Usuario u WHERE u.correo = :correo", Long.class)
					.setParameter("correo", correo.trim().toLowerCase())
					.getSingleResult();

			if (nombreExiste > 0) {
				throw new IllegalArgumentException("Ya existe un usuario con ese nombre.");
			}
			if (correoExiste > 0) {
				throw new IllegalArgumentException("Ya existe un usuario con ese correo.");
			}

			Usuario usuario = new Usuario();
			usuario.setNombre(nombre.trim());
			usuario.setCorreo(correo.trim().toLowerCase());
			usuario.setPassword(password);
			usuario.setTipo(tipo == null || tipo.isBlank() ? "usuario" : tipo.trim());

			em.persist(usuario);
			em.getTransaction().commit();
			return usuario;

		} catch (RuntimeException ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
	}

	public Usuario findUsuarioByNombre(String nombre) {
		if (nombre == null || nombre.isBlank()) {
			return null;
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Usuario> query = em.createQuery(
					"SELECT u FROM Usuario u WHERE u.nombre = :nombre", Usuario.class);
			query.setParameter("nombre", nombre.trim());
			List<Usuario> resultados = query.getResultList();
			return resultados.isEmpty() ? null : resultados.get(0);
		} finally {
			em.close();
		}
	}

	public Usuario findUsuarioByCorreo(String correo) {
		if (correo == null || correo.isBlank()) {
			return null;
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Usuario> query = em.createQuery(
					"SELECT u FROM Usuario u WHERE u.correo = :correo", Usuario.class);
			query.setParameter("correo", correo.trim().toLowerCase());
			List<Usuario> resultados = query.getResultList();
			return resultados.isEmpty() ? null : resultados.get(0);
		} finally {
			em.close();
		}
	}

	public boolean deleteUsuario(String nombre) {
		if (nombre == null || nombre.isBlank()) {
			return false;
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();
			Usuario usuario = em.find(Usuario.class, nombre.trim());
			if (usuario == null) {
				em.getTransaction().rollback();
				return false;
			}
			em.remove(usuario);
			em.getTransaction().commit();
			return true;
		} catch (RuntimeException ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
	}

	public Sale createSale(String title, String description, int status, float price,
	                       Date pubDate, String sellerEmail, File file)
			throws ParamNullException, MustBeLaterThanTodayException,
			       SaleAlreadyExistException {

		if (title == null || title.isBlank() || description == null
				|| description.isBlank() || pubDate == null
				|| sellerEmail == null || sellerEmail.isBlank()) {
			throw new ParamNullException("Faltan datos obligatorios para crear el producto.");
		}
		if (price <= 0) {
			throw new IllegalArgumentException("El precio debe ser mayor que cero.");
		}

		Date fechaLimpia = UtilDate.trim(pubDate);
		if (fechaLimpia.before(UtilDate.trim(new Date()))) {
			throw new MustBeLaterThanTodayException(
					ResourceBundle.getBundle("Etiquetas").getString(
							"DataAccess.ErrorSaleMustBeLaterThanToday"));
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			String email = sellerEmail.trim().toLowerCase();
			Seller seller = em.find(Seller.class, email);

			if (seller == null) {
				TypedQuery<Usuario> userQuery = em.createQuery(
						"SELECT u FROM Usuario u WHERE u.correo = :correo", Usuario.class);
				userQuery.setParameter("correo", email);
				List<Usuario> usuarios = userQuery.getResultList();

				if (usuarios.isEmpty()) {
					throw new IllegalArgumentException(
							"No existe un usuario registrado con el correo " + email);
				}

				Usuario usuario = usuarios.get(0);
				seller = new Seller(usuario.getCorreo(), usuario.getNombre());
				em.persist(seller);
			}

			String tituloLimpio = title.trim();
			Long duplicadas = em.createQuery(
					"SELECT COUNT(s) FROM Sale s WHERE s.seller.email = :email AND s.title = :title",
					Long.class)
					.setParameter("email", email)
					.setParameter("title", tituloLimpio)
					.getSingleResult();

			if (duplicadas > 0) {
				throw new SaleAlreadyExistException(
						ResourceBundle.getBundle("Etiquetas").getString(
								"DataAccess.SaleAlreadyExist"));
			}

			Sale sale = seller.addSale(tituloLimpio, description.trim(), status,
					price, fechaLimpia, file);
			em.persist(sale);
			em.getTransaction().commit();
			return sale;

		} catch (SaleAlreadyExistException | RuntimeException ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
	}

	public List<Sale> getSales(String desc) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s LEFT JOIN FETCH s.seller WHERE LOWER(s.title) LIKE :desc",
					Sale.class);
			query.setParameter("desc", "%" + (desc == null ? "" : desc.trim().toLowerCase()) + "%");
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		if (pubDate == null) {
			throw new IllegalArgumentException("La fecha de publicación no puede ser null.");
		}

		Date fechaLimite = UtilDate.trim(pubDate);
		String patronTitulo = "%" + (desc == null ? "" : desc.trim().toLowerCase()) + "%";

		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Sale> query = em.createQuery(
					"SELECT s FROM Sale s LEFT JOIN FETCH s.seller " +
					"WHERE LOWER(s.title) LIKE :desc AND s.pubDate <= :pubDate",
					Sale.class);
			query.setParameter("desc", patronTitulo);
			query.setParameter("pubDate", fechaLimite);
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	public Offer createOffer(Integer saleNumber, String buyerEmail, float amount) {
		if (saleNumber == null || buyerEmail == null || buyerEmail.isBlank()) {
			throw new IllegalArgumentException("La venta y el correo del comprador son obligatorios.");
		}
		if (amount <= 0) {
			throw new IllegalArgumentException("El importe de la oferta debe ser mayor que cero.");
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Sale sale = em.find(Sale.class, saleNumber);
			if (sale == null) {
				throw new IllegalArgumentException("No existe la venta indicada.");
			}

			String email = buyerEmail.trim().toLowerCase();
			if (sale.getSeller() != null && email.equalsIgnoreCase(sale.getSeller().getEmail())) {
				throw new IllegalArgumentException("No puedes hacer una oferta sobre tu propio producto.");
			}

			Seller buyer = em.find(Seller.class, email);
			if (buyer == null) {
				TypedQuery<Usuario> userQuery = em.createQuery(
						"SELECT u FROM Usuario u WHERE u.correo = :correo", Usuario.class);
				userQuery.setParameter("correo", email);
				List<Usuario> usuarios = userQuery.getResultList();
				if (usuarios.isEmpty()) {
					throw new IllegalArgumentException("No existe un usuario registrado con el correo " + email);
				}
				Usuario usuario = usuarios.get(0);
				buyer = new Seller(usuario.getCorreo(), usuario.getNombre());
				em.persist(buyer);
			}

			Offer offer = new Offer(amount, UtilDate.trim(new Date()), buyer, sale);
			em.persist(offer);
			em.getTransaction().commit();
			return offer;

		} catch (RuntimeException ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
	}

	public List<Offer> getReceivedOffers(String sellerEmail) {
		if (sellerEmail == null || sellerEmail.isBlank()) {
			return List.of();
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Offer> query = em.createQuery(
					"SELECT o FROM Offer o LEFT JOIN FETCH o.sale s LEFT JOIN FETCH o.buyer b " +
					"WHERE LOWER(s.seller.email) = :email ORDER BY o.id DESC",
					Offer.class);
			query.setParameter("email", sellerEmail.trim().toLowerCase());
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	public List<Offer> getSentOffers(String buyerEmail) {
		if (buyerEmail == null || buyerEmail.isBlank()) {
			return List.of();
		}
		EntityManager em = JPAUtil.getEntityManager();
		try {
			TypedQuery<Offer> query = em.createQuery(
					"SELECT o FROM Offer o LEFT JOIN FETCH o.sale s LEFT JOIN FETCH s.seller " +
					"WHERE LOWER(o.buyer.email) = :email ORDER BY o.id DESC",
					Offer.class);
			query.setParameter("email", buyerEmail.trim().toLowerCase());
			return query.getResultList();
		} finally {
			em.close();
		}
	}

	public void reserveOffer(Integer offerId) {
		if (offerId == null) {
			throw new IllegalArgumentException("El identificador de la oferta no puede ser null.");
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Offer offer = em.find(Offer.class, offerId);
			if (offer == null) {
				throw new IllegalArgumentException("No existe la oferta indicada.");
			}

			offer.setStatus(Offer.Status.RESERVED);
			em.merge(offer);

			Sale sale = em.find(Sale.class, offer.getSale().getSaleNumber());
			if (sale != null) {
				sale.setStatus(1);
				em.merge(sale);

				List<Offer> otherOffers = em.createQuery(
						"SELECT o FROM Offer o WHERE o.sale.saleNumber = :saleNum AND o.id <> :offerId AND o.status = :pending",
						Offer.class)
						.setParameter("saleNum", sale.getSaleNumber())
						.setParameter("offerId", offer.getId())
						.setParameter("pending", Offer.Status.PENDING)
						.getResultList();

				for (Offer other : otherOffers) {
					other.setStatus(Offer.Status.REJECTED);
					em.merge(other);
				}
			}

			em.getTransaction().commit();

		} catch (RuntimeException ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
	}

	public void rejectOffer(Integer offerId) {
		if (offerId == null) {
			throw new IllegalArgumentException("El identificador de la oferta no puede ser null.");
		}

		EntityManager em = JPAUtil.getEntityManager();
		try {
			em.getTransaction().begin();

			Offer offer = em.find(Offer.class, offerId);
			if (offer == null) {
				throw new IllegalArgumentException("No existe la oferta indicada.");
			}

			offer.setStatus(Offer.Status.REJECTED);
			em.merge(offer);
			em.getTransaction().commit();

		} catch (RuntimeException ex) {
			if (em.getTransaction().isActive()) {
				em.getTransaction().rollback();
			}
			throw ex;
		} finally {
			em.close();
		}
	}

	public BufferedImage getFile(String fileName) {
		if (fileName == null || fileName.isBlank()) {
			return null;
		}
		File file = new File(BASE_PATH + fileName);
		try {
			BufferedImage image = ImageIO.read(file);
			return image == null ? null : rescale(image);
		} catch (IOException ex) {
			System.err.println("No se pudo leer la imagen: " + ex.getMessage());
			return null;
		}
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		if (originalImage == null) {
			return null;
		}
		BufferedImage resizedImage = new BufferedImage(
				BASE_SIZE, BASE_SIZE, BufferedImage.TYPE_INT_RGB);
		Graphics2D graphics = resizedImage.createGraphics();
		graphics.drawImage(originalImage, 0, 0, BASE_SIZE, BASE_SIZE, null);
		graphics.dispose();
		return resizedImage;
	}
}
