package Model.dao;

import conexion.JPAUtil;
import Model.Entities.Pedido;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class PedidoDAO {

    public List<Pedido> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Pedido p ORDER BY p.fecha DESC", Pedido.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Pedido findById(Long idPedido) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Pedido.class, idPedido);
        } finally {
            em.close();
        }
    }

    public Pedido updateEstado(Long idPedido, String nuevoEstado) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Pedido existente = em.find(Pedido.class, idPedido);
            existente.setEstado(nuevoEstado);
            tx.commit();
            return existente;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Error al actualizar estado de pedido", e);
        } finally {
            em.close();
        }
    }
}
