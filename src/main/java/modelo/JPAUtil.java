package modelo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class JPAUtil { 
 
    private static final EntityManagerFactory ENTITY_MANAGER_FACTORY =
            Persistence.createEntityManagerFactory("miUnidadPersistencia");

    private JPAUtil() {
    }

    public static EntityManager getEntityManager() {
        if (!ENTITY_MANAGER_FACTORY.isOpen()) {
            throw new IllegalStateException("EntityManagerFactory está cerrado");
        }
        return ENTITY_MANAGER_FACTORY.createEntityManager();
    }

    public static void close() {
        if (ENTITY_MANAGER_FACTORY.isOpen()) {
            ENTITY_MANAGER_FACTORY.close();
        }
    }
}
