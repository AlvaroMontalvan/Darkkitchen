package Model.Services;

import Model.dao.InsumoDAO;
import Model.dao.DetalleRecetaDAO;
import Model.Entities.Insumo;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InsumoService {

    public static final String SIN_STOCK = "SIN_STOCK";
    public static final String BAJO_MINIMO = "BAJO_MINIMO";
    public static final String OPTIMO = "OPTIMO";

    private final InsumoDAO dao = new InsumoDAO();
    private final DetalleRecetaDAO recetaDao = new DetalleRecetaDAO();

    public List<Insumo> obtenerInsumos() {
        return dao.findAll();
    }

    public Insumo obtenerInsumoPorId(Long idInsumo) {
        return dao.findById(idInsumo);
    }

    public Map<Long, String> calcularEstadosInsumos(List<Insumo> listaInsumos) {
        Map<Long, String> estados = new HashMap<>();
        for (Insumo insumo : listaInsumos) {
            estados.put(insumo.getIdInsumo(), determinarEstado(insumo.getStockActual(), insumo.getStockMinimo()));
        }
        return estados;
    }

    private String determinarEstado(Double stockActual, Double stockMinimo) {
        if (stockActual == null || stockActual == 0) {
            return SIN_STOCK;
        }
        if (stockActual < stockMinimo) {
            return BAJO_MINIMO;
        }
        return OPTIMO;
    }

    public boolean validarReduccion(Insumo insumoActual, Double cantidad) {
        return cantidadNoSuperaStock(cantidad, insumoActual.getStockActual());
    }

    private boolean cantidadNoSuperaStock(Double cantidad, Double stockActual) {
        return cantidad != null && cantidad <= stockActual;
    }

    public Insumo actualizarStock(Insumo insumoActual, String tipoMovimiento, Double cantidad) {
        Double nuevoStock = calcularNuevoStock(insumoActual.getStockActual(), tipoMovimiento, cantidad);
        insumoActual.setStockActual(nuevoStock);
        return dao.updateStock(insumoActual.getIdInsumo(), nuevoStock);
    }

    /** Redondea a 2 decimales antes de persistir: la resta/suma binaria de
     *  "double" deja residuos como 0.09999999999999998 en vez de 0.1. */
    private Double calcularNuevoStock(Double stockActual, String tipoMovimiento, Double cantidad) {
        Double nuevoStock = "reduccion".equals(tipoMovimiento) ? stockActual - cantidad : stockActual + cantidad;
        return redondear(nuevoStock);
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

    public boolean validarNombre(String nombre) {
        return esNombreNoVacio(nombre) && !dao.existsByNombre(nombre);
    }

    public boolean validarNombre(String nombre, Long idInsumo) {
        return esNombreNoVacio(nombre) && !dao.existsByNombreExcluyendoId(nombre, idInsumo);
    }

    private boolean esNombreNoVacio(String nombre) {
        return nombre != null && !nombre.trim().isEmpty();
    }

    public Insumo crearInsumo(String nombre, String unidadMedida, Double stockMinimo, Double stockInicial) {
        Insumo nuevoInsumo = new Insumo(nombre, unidadMedida, stockInicial, stockMinimo);
        return dao.save(nuevoInsumo);
    }

    public Insumo actualizarInsumo(Long idInsumo, String nombre, String unidadMedida, Double stockMinimo) {
        Insumo insumoEditado = new Insumo(idInsumo, nombre, unidadMedida, stockMinimo);
        return dao.update(insumoEditado);
    }

    public boolean estaUsadoEnReceta(Long idInsumo) {
        return recetaDao.countByInsumo(idInsumo) > 0;
    }

    public void eliminarInsumo(Long idInsumo) {
        dao.delete(idInsumo);
    }
}
