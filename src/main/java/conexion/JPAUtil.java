package conexion;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Punto unico de acceso a JPA/Hibernate: el EntityManagerFactory se crea una
 * sola vez por despliegue de la aplicacion (leyendo la persistence-unit
 * "darkKitchenPU" de persistence.xml) y cada DAO pide un EntityManager nuevo
 * por operacion, que debe cerrar al terminar.
 */
public final class JPAUtil {

    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("darkKitchenPU");

    private JPAUtil() {
    }

    public static EntityManager getEntityManager() {
        return EMF.createEntityManager();
    }
}
