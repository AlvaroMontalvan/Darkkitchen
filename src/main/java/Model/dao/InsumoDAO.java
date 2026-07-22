package Model.dao;

import conexion.JPAUtil;
import Model.Entities.Insumo;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.Collections;
import java.util.List;

public class InsumoDAO {

    public List<Insumo> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT i FROM Insumo i ORDER BY i.nombre", Insumo.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Insumo findById(Long idInsumo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Insumo.class, idInsumo);
        } finally {
            em.close();
        }
    }

    public List<Insumo> findByIds(List<Long> idsInsumos) {
        if (idsInsumos == null || idsInsumos.isEmpty()) {
            return Collections.emptyList();
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT i FROM Insumo i WHERE i.idInsumo IN :ids", Insumo.class)
                    .setParameter("ids", idsInsumos)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public boolean existsByNombre(String nombre) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(i) FROM Insumo i WHERE i.nombre = :nombre", Long.class)
                    .setParameter("nombre", nombre)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    public boolean existsByNombreExcluyendoId(String nombre, Long idInsumo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(i) FROM Insumo i WHERE i.nombre = :nombre AND i.idInsumo <> :idInsumo", Long.class)
                    .setParameter("nombre", nombre)
                    .setParameter("idInsumo", idInsumo)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    public Insumo save(Insumo nuevoInsumo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(nuevoInsumo);
            tx.commit();
            return nuevoInsumo;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al guardar insumo", e);
        } finally {
            em.close();
        }
    }

    public Insumo update(Insumo insumoEditado) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Insumo existente = em.find(Insumo.class, insumoEditado.getIdInsumo());
            existente.setNombre(insumoEditado.getNombre());
            existente.setUnidadMedida(insumoEditado.getUnidadMedida());
            existente.setStockMinimo(insumoEditado.getStockMinimo());
            tx.commit();
            return existente;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al actualizar insumo", e);
        } finally {
            em.close();
        }
    }

    public Insumo updateStock(Long idInsumo, Double nuevoStock) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Insumo existente = em.find(Insumo.class, idInsumo);
            existente.setStockActual(nuevoStock);
            tx.commit();
            return existente;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al actualizar stock de insumo", e);
        } finally {
            em.close();
        }
    }

    public void delete(Long idInsumo) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Insumo existente = em.find(Insumo.class, idInsumo);
            if (existente != null) {
                em.remove(existente);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al eliminar insumo", e);
        } finally {
            em.close();
        }
    }
}
