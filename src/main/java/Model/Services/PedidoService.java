package Model.Services;

import Model.dao.PedidoDAO;
import Model.dao.DetalleRecetaDAO;
import Model.dao.InsumoDAO;
import Model.Entities.Pedido;
import Model.Entities.DetalleReceta;
import Model.Entities.Insumo;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoService {

    private static final List<String> ETAPAS = List.of("Recibido", "En preparación", "Listo", "Entregado");

    private final PedidoDAO pedidoDao = new PedidoDAO();
    private final DetalleRecetaDAO recetaDao = new DetalleRecetaDAO();
    private final InsumoDAO insumoDao = new InsumoDAO();

    public List<Pedido> obtenerPedidos() {
        return pedidoDao.findAll();
    }

    public Pedido obtenerPedidoPorId(Long idPedido) {
        return pedidoDao.findById(idPedido);
    }

    public List<DetalleReceta> obtenerRecetaDePlato(Long idPlato) {
        return recetaDao.findByPlato(idPlato);
    }

    public List<Insumo> obtenerInsumosDeReceta(List<DetalleReceta> recetaPlato) {
        List<Long> idsInsumos = new ArrayList<>();
        for (DetalleReceta detalle : recetaPlato) {
            idsInsumos.add(detalle.getIdInsumo());
        }
        return insumoDao.findByIds(idsInsumos);
    }

    /** Los insumos de la receta solo se consumen una vez, al entrar a "En
     *  preparación" (ahi es cuando la cocina realmente los usa). Avanzar
     *  "En preparación" -> "Listo" o "Listo" -> "Entregado" no debe volver a
     *  validar ni descontar stock: si lo hiciera, cada pedido consumiria su
     *  receta hasta 3 veces (una por cada clic en avanzar) y terminaria
     *  agotando insumos compartidos con otros platos sin motivo real. */
    public boolean requiereConsumirStock(Pedido pedidoActual) {
        return esRecibido(pedidoActual.getEstado());
    }

    private boolean esRecibido(String estadoActual) {
        return "Recibido".equals(estadoActual);
    }

    /** La receta siempre guarda su cantidad en la misma unidad con la que el
     *  insumo fue registrado (ya no se elige unidad al crear/editar el
     *  plato), asi que la comparacion es directa: sin conversion. */
    public boolean validarStock(List<DetalleReceta> recetaPlato, List<Insumo> insumosReceta) {
        Map<Long, Insumo> insumoPorId = indexarInsumos(insumosReceta);
        for (DetalleReceta detalle : recetaPlato) {
            Insumo insumo = insumoPorId.get(detalle.getIdInsumo());
            if (insumo == null) {
                return false;
            }
            if (!alcanzaStock(detalle.getCantidad(), insumo.getStockActual())) {
                return false;
            }
        }
        return true;
    }

    private boolean alcanzaStock(Double cantidadRequerida, Double stockActual) {
        return stockActual != null && stockActual >= cantidadRequerida;
    }

    public List<Insumo> descontarStock(List<DetalleReceta> recetaPlato, List<Insumo> insumosReceta) {
        Map<Long, Insumo> insumoPorId = indexarInsumos(insumosReceta);
        List<Insumo> insumosActualizados = new ArrayList<>();
        for (DetalleReceta detalle : recetaPlato) {
            Insumo insumo = insumoPorId.get(detalle.getIdInsumo());
            if (insumo == null) {
                continue;
            }
            Double nuevoStock = calcularNuevoStock(insumo.getStockActual(), detalle.getCantidad());
            insumo.setStockActual(nuevoStock);
            insumosActualizados.add(insumoDao.updateStock(insumo.getIdInsumo(), nuevoStock));
        }
        return insumosActualizados;
    }

    /** Redondea a 2 decimales antes de persistir: la resta binaria de "double"
     *  deja residuos como 0.09999999999999998 en vez de 0.1. */
    private Double calcularNuevoStock(Double stockActual, Double cantidadRequerida) {
        return redondear(stockActual - cantidadRequerida);
    }

    public Pedido avanzarPedido(Pedido pedidoActual) {
        String estadoActual = pedidoActual.getEstado();
        String nuevoEstado = calcularSiguienteEtapa(estadoActual);
        pedidoActual.setEstado(nuevoEstado);
        return pedidoDao.updateEstado(pedidoActual.getIdPedido(), nuevoEstado);
    }

    private String calcularSiguienteEtapa(String estadoActual) {
        int indice = ETAPAS.indexOf(estadoActual);
        return indice >= 0 && indice < ETAPAS.size() - 1 ? ETAPAS.get(indice + 1) : estadoActual;
    }

    public boolean requiereRevertirStock(Pedido pedidoActual) {
        return esEnPreparacion(pedidoActual.getEstado());
    }

    private boolean esEnPreparacion(String estadoActual) {
        return "En preparación".equals(estadoActual);
    }

    public List<Insumo> revertirStock(List<DetalleReceta> recetaPlato, List<Insumo> insumosReceta) {
        Map<Long, Insumo> insumoPorId = indexarInsumos(insumosReceta);
        List<Insumo> insumosRevertidos = new ArrayList<>();
        for (DetalleReceta detalle : recetaPlato) {
            Insumo insumo = insumoPorId.get(detalle.getIdInsumo());
            if (insumo == null) {
                continue;
            }
            Double stockRevertido = calcularStockRevertido(insumo.getStockActual(), detalle.getCantidad());
            insumo.setStockActual(stockRevertido);
            insumosRevertidos.add(insumoDao.updateStock(insumo.getIdInsumo(), stockRevertido));
        }
        return insumosRevertidos;
    }

    /** Redondea a 2 decimales antes de persistir (ver calcularNuevoStock). */
    private Double calcularStockRevertido(Double stockActual, Double cantidadConsumida) {
        return redondear(stockActual + cantidadConsumida);
    }

    public Pedido retrocederPedido(Pedido pedidoActual) {
        String estadoActual = pedidoActual.getEstado();
        String estadoAnterior = calcularEtapaAnterior(estadoActual);
        pedidoActual.setEstado(estadoAnterior);
        return pedidoDao.updateEstado(pedidoActual.getIdPedido(), estadoAnterior);
    }

    private String calcularEtapaAnterior(String estadoActual) {
        int indice = ETAPAS.indexOf(estadoActual);
        return indice > 0 ? ETAPAS.get(indice - 1) : estadoActual;
    }

    private Map<Long, Insumo> indexarInsumos(List<Insumo> insumos) {
        Map<Long, Insumo> insumoPorId = new HashMap<>();
        for (Insumo insumo : insumos) {
            insumoPorId.put(insumo.getIdInsumo(), insumo);
        }
        return insumoPorId;
    }

    /** La aritmetica binaria de "double" no representa exacto casi ningun
     *  decimal (1.0 - 0.9 da 0.09999999999999998, no 0.1): sin este paso ese
     *  residuo quedaria guardado en stock_actual. */
    private Double redondear(Double valor) {
        if (valor == null) {
            return null;
        }
        return Math.round(valor * 100.0) / 100.0;
    }
}
