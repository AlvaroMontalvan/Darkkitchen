package Model.Services;

import Model.dao.MarcaDAO;
import Model.dao.PlatoDAO;
import Model.Entities.Marca;


import java.util.List;

public class MarcaService {

    private final MarcaDAO dao = new MarcaDAO();
    private final PlatoDAO platoDao = new PlatoDAO();

    public List<Marca> obtenerMarcas() {
        return dao.findAll();
    }

    public Marca obtenerMarcaPorId(Long idMarca) {
        return dao.findById(idMarca);
    }

    public boolean validarNombre(String nombre) {
        return esNombreNoVacio(nombre) && !dao.existsByNombre(nombre);
    }

    public boolean validarNombre(String nombre, Long idMarca) {
        return esNombreNoVacio(nombre) && !dao.existsByNombreExcluyendoId(nombre, idMarca);
    }

    private boolean esNombreNoVacio(String nombre) {
        return nombre != null && !nombre.trim().isEmpty();
    }

    public Marca crearMarca(String nombre, String descripcion, String color) {
        Marca nuevaMarca = new Marca(nombre, descripcion, color);
        return dao.save(nuevaMarca);
    }

    public Marca actualizarMarca(Long idMarca, String nombre, String descripcion, String color) {
        Marca marcaEditada = new Marca(idMarca, nombre, descripcion, color);
        return dao.update(marcaEditada);
    }

    public boolean tienePlatosAsociados(Long idMarca) {
        return platoDao.countByMarca(idMarca) > 0;
    }

    public void eliminarMarca(Long idMarca) {
        dao.delete(idMarca);
    }
}
