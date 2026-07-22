package Model.dao;

import conexion.JPAUtil;
import Model.Entities.Marca;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class MarcaDAO {

    public List<Marca> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT m FROM Marca m ORDER BY m.nombre", Marca.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Marca findById(Long idMarca) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Marca.class, idMarca);
        } finally {
            em.close();
        }
    }

    public boolean existsByNombre(String nombre) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(m) FROM Marca m WHERE m.nombre = :nombre", Long.class)
                    .setParameter("nombre", nombre)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    public boolean existsByNombreExcluyendoId(String nombre, Long idMarca) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(m) FROM Marca m WHERE m.nombre = :nombre AND m.idMarca <> :idMarca", Long.class)
                    .setParameter("nombre", nombre)
                    .setParameter("idMarca", idMarca)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    public Marca save(Marca nuevaMarca) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(nuevaMarca);
            tx.commit();
            return nuevaMarca;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al guardar marca", e);
        } finally {
            em.close();
        }
    }

    public Marca update(Marca marcaEditada) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Marca existente = em.find(Marca.class, marcaEditada.getIdMarca());
            existente.setNombre(marcaEditada.getNombre());
            existente.setDescripcion(marcaEditada.getDescripcion());
            existente.setColor(marcaEditada.getColor());
            tx.commit();
            return existente;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al actualizar marca", e);
        } finally {
            em.close();
        }
    }

    public void delete(Long idMarca) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Marca existente = em.find(Marca.class, idMarca);
            if (existente != null) {
                em.remove(existente);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al eliminar marca", e);
        } finally {
            em.close();
        }
    }
}
