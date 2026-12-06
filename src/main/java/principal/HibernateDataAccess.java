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
            usuario.setTipo(tipo == null || tipo.isBlank() ? "usuario" : tipo);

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
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Usuario usuario = em.find(Usuario.class, nombre);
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
        if (pubDate.before(UtilDate.trim(new Date()))) {
            throw new MustBeLaterThanTodayException(
                    ResourceBundle.getBundle("Etiquetas").getString(
                            "DataAccess.ErrorSaleMustBeLaterThanToday"));
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            String email = sellerEmail.trim().toLowerCase();
            Seller seller = em.find(Seller.class, email);

            // Si todavía no hay Seller, se obtiene el usuario registrado por correo
            // y se crea su registro de vendedor.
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

            Long duplicadas = em.createQuery(
                    "SELECT COUNT(s) FROM Sale s WHERE s.seller.email = :email AND s.title = :title",
                    Long.class)
                    .setParameter("email", email)
                    .setParameter("title", title.trim())
                    .getSingleResult();

            if (duplicadas > 0) {
                throw new SaleAlreadyExistException(
                        ResourceBundle.getBundle("Etiquetas").getString(
                                "DataAccess.SaleAlreadyExist"));
            }

            Sale sale = seller.addSale(title.trim(), description.trim(), status,
                    price, pubDate, file);
            em.persist(sale);
            em.getTransaction().commit();
            return sale;

        } catch (SaleAlreadyExistException ex) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw ex;
        } catch (RuntimeException ex) {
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
                    "SELECT s FROM Sale s WHERE s.title LIKE :desc", Sale.class);
            query.setParameter("desc", "%" + (desc == null ? "" : desc) + "%");
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Sale> getPublishedSales(String desc, Date pubDate) {
        if (pubDate == null) {
            throw new IllegalArgumentException("La fecha de publicación no puede ser null.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Sale> query = em.createQuery(
                    "SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :pubDate",
                    Sale.class);
            query.setParameter("desc", "%" + (desc == null ? "" : desc) + "%");
            query.setParameter("pubDate", pubDate);
            return query.getResultList();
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
