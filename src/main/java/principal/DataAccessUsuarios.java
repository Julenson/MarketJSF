package principal;

import jakarta.persistence.EntityManager;
import modelo.JPAUtil;
import modelo.dominio.Usuario;

public class DataAccessUsuarios {
	 public Usuario createAndStoreUsuario(String nombre, String password,
			 String tipo) {
			 EntityManager em = JPAUtil.getEntityManager();
			 Usuario u = new Usuario();
			 try {
			 em.getTransaction().begin();
			 u.setNombre(nombre);
			 u.setPassword(password);
			 u.setTipo(tipo);
			 em.persist(u);;
			 em.getTransaction().commit();


			 } catch (Exception ex) {
			 if (em.getTransaction().isActive()) {
			 em.getTransaction().rollback();
			 }
			 throw ex;
			 } finally {
			 em.close();
			 }
			 return u;

			 }
	
	 
	 
	 public boolean deleteUsuario(String usuario) {
		 EntityManager em = JPAUtil.getEntityManager();
		 try {
			 em.getTransaction().begin();
			 Usuario u = em.find(Usuario.class, usuario);
			 if(u == null) {
				 System.out.println("Error: el usuario no existe: " + usuario);
				 em.getTransaction().rollback();
				 return false;
			 }
			 em.remove(u);
			 em.getTransaction().commit();
			 return true;
			 
		 }
		 catch (Exception e) {
			 if (em.getTransaction().isActive()) {
				 em.getTransaction().rollback();
			 }
			 System.out.println("Error: " + e.toString());
			 return false;
		 } 
		 finally {
			 em.close();
		 
		 }
		 
	 }
	 
	
}
