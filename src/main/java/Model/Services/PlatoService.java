package Model.Services;

import Model.dao.PlatoDAO;
import Model.dao.DetalleRecetaDAO;
import Model.dao.MarcaDAO;
import Model.dao.InsumoDAO;
import Model.Entities.Plato;
import Model.Entities.Marca;
import Model.Entities.Insumo;
import Model.Entities.DetalleReceta;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlatoService {

    private final PlatoDAO dao = new PlatoDAO();
    private final DetalleRecetaDAO recetaDao = new DetalleRecetaDAO();
    private final MarcaDAO marcaDao = new MarcaDAO();
    private final InsumoDAO insumoDao = new InsumoDAO();

    public List<Plato> obtenerPlatos() {
        List<Plato> listaPlatos = dao.findAll();
        adjuntarRecetas(listaPlatos);
        return listaPlatos;
    }

    public Plato obtenerPlatoPorId(Long idPlato) {
        Plato platoActual = dao.findById(idPlato);
        if (platoActual != null) {
            platoActual.setReceta(recetaDao.findByPlato(idPlato));
        }
        return platoActual;
    }

    public List<Marca> obtenerMarcas() {
        return marcaDao.findAll();
    }

    public List<Insumo> obtenerInsumos() {
        return insumoDao.findAll();
    }

    /** Para crear. */
    public boolean validarNombre(String nombre, Long idMarca) {
        boolean noVacio = esNombreNoVacio(nombre);
        boolean noRepetido = !dao.existsByNombreYMarca(nombre, idMarca);
        return noVacio && noRepetido;
    }
    /** Para actualizar*/
     public boolean validarNombre(String nombre, Long idMarca, Long idPlato) {
        boolean noVacio = esNombreNoVacio(nombre);
        boolean noRepetido = !dao.existsByNombreYMarcaExcluyendoId(nombre, idMarca, idPlato);
        return noVacio && noRepetido;
    }

    private boolean esNombreNoVacio(String nombre) {
        return nombre != null && !nombre.trim().isEmpty();
    }

    public boolean validarInsumosNoDuplicados(List<Long> idsInsumos) {
        Map<Long, Integer> ocurrencias = contarOcurrencias(idsInsumos);
        return ocurrencias.values().stream().allMatch(cantidad -> cantidad <= 1);
    }

    private Map<Long, Integer> contarOcurrencias(List<Long> idsInsumos) {
        Map<Long, Integer> ocurrencias = new HashMap<>();
        for (Long id : idsInsumos) {
            ocurrencias.merge(id, 1, Integer::sum);
        }
        return ocurrencias;
    }

    /** Ya no se recibe unidad del formulario: la receta siempre usa la unidad
     *  con la que el insumo fue registrado, asi que solo queda validar que
     *  haya al menos un insumo, que las listas cuadren y que las cantidades
     *  sean positivas (sin consultar la BD). */
    public boolean validarCantidades(List<Long> idsInsumos, List<Double> cantidades) {
        if (idsInsumos.isEmpty() || idsInsumos.size() != cantidades.size()) {
            return false;
        }
        return tieneCantidadPositiva(cantidades);
    }

    private boolean tieneCantidadPositiva(List<Double> cantidades) {
        return cantidades.stream().allMatch(c -> c != null && c > 0);
    }

    public Plato crearPlato(String nombre, Long idMarca, List<Long> idsInsumos, List<Double> cantidades) {
        Plato nuevoPlato = new Plato(nombre, idMarca);
        Plato platoGuardado = dao.save(nuevoPlato);

        List<DetalleReceta> nuevosDetalles = construirDetalles(platoGuardado.getIdPlato(), idsInsumos, cantidades);
        List<DetalleReceta> detallesGuardados = recetaDao.saveAll(nuevosDetalles);
        platoGuardado.setReceta(detallesGuardados);
        return platoGuardado;
    }

    public Plato actualizarPlato(Long idPlato, String nombre, Long idMarca, List<Long> idsInsumos, List<Double> cantidades) {
        Plato platoEditado = new Plato(idPlato, nombre, idMarca);
        Plato platoActualizado = dao.update(platoEditado);

        List<DetalleReceta> detallesEditados = construirDetalles(idPlato, idsInsumos, cantidades);
        List<DetalleReceta> detallesActualizados = recetaDao.updateByPlato(idPlato, detallesEditados);
        platoActualizado.setReceta(detallesActualizados);
        return platoActualizado;
    }

    /** DetalleReceta ya no guarda su propia unidad (detalle_receta no tiene
     *  esa columna): siempre es la del insumo referenciado, asi que no hace
     *  falta consultar la BD para armar la receta. */
    private List<DetalleReceta> construirDetalles(Long idPlato, List<Long> idsInsumos, List<Double> cantidades) {
        List<DetalleReceta> detalles = new ArrayList<>();
        for (int i = 0; i < idsInsumos.size(); i++) {
            detalles.add(new DetalleReceta(idPlato, idsInsumos.get(i), cantidades.get(i)));
        }
        return detalles;
    }

    public void eliminarPlato(Long idPlato) {
        recetaDao.deleteByPlato(idPlato);
        dao.delete(idPlato);
    }

    private void adjuntarRecetas(List<Plato> listaPlatos) {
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
    }
}
