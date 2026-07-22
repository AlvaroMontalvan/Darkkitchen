package Model.Services;

import Model.dao.PlatoDAO;
import Model.dao.DetalleRecetaDAO;
import Model.dao.InsumoDAO;
import Model.Entities.Plato;
import Model.Entities.Insumo;
import Model.Entities.DetalleReceta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DisponibilidadService {

    public static final String DISPONIBLE = "DISPONIBLE";
    public static final String BLOQUEADO = "BLOQUEADO";

    private final PlatoDAO platoDao = new PlatoDAO();
    private final DetalleRecetaDAO recetaDao = new DetalleRecetaDAO();
    private final InsumoDAO insumoDao = new InsumoDAO();

    public List<Plato> obtenerPlatosConReceta() {
        List<Plato> listaPlatos = platoDao.findAll();
        List<Long> idsPlatos = new ArrayList<>();
        for (Plato plato : listaPlatos) {
            idsPlatos.add(plato.getIdPlato());
        }
        List<DetalleReceta> listaRecetas = recetaDao.findByPlatos(idsPlatos);
        Map<Long, List<DetalleReceta>> recetasPorPlato = new HashMap<>();
        for (DetalleReceta detalle : listaRecetas) {
            recetasPorPlato.computeIfAbsent(detalle.getIdPlato(), k -> new ArrayList<>()).add(detalle);
        }
        for (Plato plato : listaPlatos) {
            plato.setReceta(recetasPorPlato.getOrDefault(plato.getIdPlato(), new ArrayList<>()));
        }
        return listaPlatos;
    }

    public List<Insumo> obtenerInsumos() {
        return insumoDao.findAll();
    }

    public Map<Long, String> calcularDisponibilidad(List<Plato> listaPlatos, List<Insumo> listaInsumos) {
        Map<Long, Insumo> insumoPorId = new HashMap<>();
        for (Insumo insumo : listaInsumos) {
            insumoPorId.put(insumo.getIdInsumo(), insumo);
        }
        Map<Long, String> estadosPlatos = new HashMap<>();
        for (Plato plato : listaPlatos) {
            boolean alcanza = alcanzaStock(plato.getReceta(), insumoPorId);
            estadosPlatos.put(plato.getIdPlato(), determinarEstado(alcanza));
        }
        return estadosPlatos;
    }

    /** La receta siempre guarda su cantidad en la misma unidad con la que el
     *  insumo fue registrado (ya no se elige unidad al crear/editar el
     *  plato), asi que la comparacion es directa: sin conversion. */
    private boolean alcanzaStock(List<DetalleReceta> receta, Map<Long, Insumo> insumoPorId) {
        for (DetalleReceta detalle : receta) {
            Insumo insumo = insumoPorId.get(detalle.getIdInsumo());
            if (insumo == null) {
                return false;
            }
            if (insumo.getStockActual() < detalle.getCantidad()) {
                return false;
            }
        }
        return true;
    }

    private String determinarEstado(boolean alcanza) {
        return alcanza ? DISPONIBLE : BLOQUEADO;
    }

    public Map<Insumo, Double> obtenerInsumosFaltantes(Long idPlato) {
        List<DetalleReceta> recetaPlato = recetaDao.findByPlato(idPlato);
        List<Long> idsInsumos = new ArrayList<>();
        for (DetalleReceta detalle : recetaPlato) {
            idsInsumos.add(detalle.getIdInsumo());
        }
        List<Insumo> insumosReceta = insumoDao.findByIds(idsInsumos);
        Map<Long, Insumo> insumoPorId = new HashMap<>();
        for (Insumo insumo : insumosReceta) {
            insumoPorId.put(insumo.getIdInsumo(), insumo);
        }

        Map<Insumo, Double> insumosFaltantes = new LinkedHashMap<>();
        for (DetalleReceta detalle : recetaPlato) {
            Insumo insumo = insumoPorId.get(detalle.getIdInsumo());
            if (insumo == null) {
                continue;
            }
            Double cantidadRequerida = detalle.getCantidad();
            Double stockActual = insumo.getStockActual();
            if (stockActual < cantidadRequerida) {
                Double cantidadFaltante = calcularFaltante(cantidadRequerida, stockActual);
                insumosFaltantes.put(insumo, cantidadFaltante);
            }
        }
        return insumosFaltantes;
    }

    private Double calcularFaltante(Double cantidadRequerida, Double stockActual) {
        return cantidadRequerida - stockActual;
    }

    public List<Plato> filtrarPlatos(List<Plato> listaPlatos, Map<Long, String> estadosPlatos, Long idMarca, String estado) {
        List<Plato> platosFiltrados = new ArrayList<>();
        for (Plato plato : listaPlatos) {
            if (coincideMarca(plato, idMarca) && coincideEstado(plato.getIdPlato(), estadosPlatos, estado)) {
                platosFiltrados.add(plato);
            }
        }
        return platosFiltrados;
    }

    private boolean coincideMarca(Plato plato, Long idMarca) {
        return idMarca == null || plato.getIdMarca().equals(idMarca);
    }

    private boolean coincideEstado(Long idPlato, Map<Long, String> estadosPlatos, String estado) {
        return estado == null || estado.isEmpty() || estado.equals(estadosPlatos.get(idPlato));
    }
}
