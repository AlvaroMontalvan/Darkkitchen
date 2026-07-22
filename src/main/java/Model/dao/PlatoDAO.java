package Model.dao;

import conexion.JPAUtil;
import Model.Entities.Plato;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class PlatoDAO {

    public List<Plato> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Plato p ORDER BY p.nombre", Plato.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Plato findById(Long idPlato) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Plato.class, idPlato);
        } finally {
            em.close();
        }
    }

    public Plato save(Plato nuevoPlato) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(nuevoPlato);
            tx.commit();
            return nuevoPlato;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al guardar plato", e);
        } finally {
            em.close();
        }
    }

    public Plato update(Plato platoEditado) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Plato existente = em.find(Plato.class, platoEditado.getIdPlato());
            existente.setNombre(platoEditado.getNombre());
            existente.setIdMarca(platoEditado.getIdMarca());
            tx.commit();
            return existente;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al actualizar plato", e);
        } finally {
            em.close();
        }
    }

    public void delete(Long idPlato) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Plato existente = em.find(Plato.class, idPlato);
            if (existente != null) {
                em.remove(existente);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al eliminar plato", e);
        } finally {
            em.close();
        }
    }

    /** El nombre de un plato solo debe ser unico dentro de su propia marca:
     *  dos restaurantes distintos pueden tener un plato con el mismo nombre. */
    public boolean existsByNombreYMarca(String nombre, Long idMarca) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(p) FROM Plato p WHERE p.nombre = :nombre AND p.idMarca = :idMarca", Long.class)
                    .setParameter("nombre", nombre)
                    .setParameter("idMarca", idMarca)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    public boolean existsByNombreYMarcaExcluyendoId(String nombre, Long idMarca, Long idPlato) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(p) FROM Plato p WHERE p.nombre = :nombre AND p.idMarca = :idMarca AND p.idPlato <> :idPlato", Long.class)
                    .setParameter("nombre", nombre)
                    .setParameter("idMarca", idMarca)
                    .setParameter("idPlato", idPlato)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    public Long countByMarca(Long idMarca) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT COUNT(p) FROM Plato p WHERE p.idMarca = :idMarca", Long.class)
                    .setParameter("idMarca", idMarca)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
