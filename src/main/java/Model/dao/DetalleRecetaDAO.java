package Model.dao;

import conexion.JPAUtil;
import Model.Entities.DetalleReceta;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.Collections;
import java.util.List;

public class DetalleRecetaDAO {

    public List<DetalleReceta> findByPlatos(List<Long> idsPlatos) {
        if (idsPlatos == null || idsPlatos.isEmpty()) {
            return Collections.emptyList();
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT d FROM DetalleReceta d WHERE d.idPlato IN :idsPlatos", DetalleReceta.class)
                    .setParameter("idsPlatos", idsPlatos)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<DetalleReceta> findByPlato(Long idPlato) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT d FROM DetalleReceta d WHERE d.idPlato = :idPlato", DetalleReceta.class)
                    .setParameter("idPlato", idPlato)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<DetalleReceta> saveAll(List<DetalleReceta> detalles) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            for (DetalleReceta detalle : detalles) {
                em.persist(detalle);
            }
            tx.commit();
            return detalles;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al guardar detalles de receta", e);
        } finally {
            em.close();
        }
    }

    /** Reemplaza por completo la receta de un plato: borra lo anterior e inserta los detalles nuevos. */
    public List<DetalleReceta> updateByPlato(Long idPlato, List<DetalleReceta> detalles) {
        deleteByPlato(idPlato);
        return saveAll(detalles);
    }

    public void deleteByPlato(Long idPlato) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery("DELETE FROM DetalleReceta d WHERE d.idPlato = :idPlato")
                    .setParameter("idPlato", idPlato)
                    .executeUpdate();
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al eliminar detalles de receta por plato", e);
        } finally {
            em.close();
        }
    }

    public Long countByInsumo(Long idInsumo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT COUNT(d) FROM DetalleReceta d WHERE d.idInsumo = :idInsumo", Long.class)
                    .setParameter("idInsumo", idInsumo)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
