package Controller;

import Model.Services.MarcaService;
import Model.Entities.Marca;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/marcas")
public class MarcaServlet extends HttpServlet {

    private final MarcaService service = new MarcaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ruteador(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ruteador(request, response);
    }

    /** Unico punto de entrada para doGet y doPost: interpreta "accion" (y el
     *  verbo HTTP cuando una misma accion significa algo distinto segun se
     *  pida el formulario o se confirme el envio) y delega al metodo con
     *  nombre descriptivo correspondiente. */
    private void ruteador(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accion = request.getParameter("accion");
        boolean esGet = "GET".equalsIgnoreCase(request.getMethod());

        switch (accion == null ? "" : accion) {
            case "crear":
                if (esGet) {
                    solicitarCrearMarca(request, response);
                } else {
                    confirmarCrearMarca(request, response);
                }
                break;
            case "editar":
                if (esGet) {
                    solicitarEditarMarca(request, response);
                } else {
                    confirmarEditarMarca(request, response);
                }
                break;
            case "eliminar":
                if (esGet) {
                    solicitarEliminarMarca(request, response);
                } else {
                    confirmarEliminarMarca(request, response);
                }
                break;
            default:
                ingresarVMarcas(request, response);
                break;
        }
    }

    // Ingresar al modulo -> presentar lista de marcas
    private void ingresarVMarcas(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("marcas", service.obtenerMarcas());
        request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
    }

    // Solicita el formulario en blanco para crear una marca
    private void solicitarCrearMarca(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("modo", "crear");
        request.setAttribute("marcas", service.obtenerMarcas());
        request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
    }

    // Envia los datos del formulario -> valida y crea la marca
    private void confirmarCrearMarca(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");
        String color = request.getParameter("color");

        boolean esValido = service.validarNombre(nombre);
        if (!esValido) {
            request.setAttribute("error", "El nombre es obligatorio y no puede repetirse");
            request.setAttribute("modo", "crear");
            request.setAttribute("marcas", service.obtenerMarcas());
            request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
            return;
        }

        service.crearMarca(nombre, descripcion, color);
        request.setAttribute("marcas", service.obtenerMarcas());
        request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
    }

    // Solicita el formulario con los datos actuales de la marca a editar
    private void solicitarEditarMarca(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idMarca = Long.valueOf(request.getParameter("idMarca"));
        Marca marcaActual = service.obtenerMarcaPorId(idMarca);
        request.setAttribute("modo", "editar");
        request.setAttribute("marca", marcaActual);
        request.setAttribute("marcas", service.obtenerMarcas());
        request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
    }

    // Envia los cambios del formulario -> valida y actualiza la marca
    private void confirmarEditarMarca(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idMarca = Long.valueOf(request.getParameter("idMarca"));
        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");
        String color = request.getParameter("color");

        boolean esValido = service.validarNombre(nombre, idMarca);
        if (!esValido) {
            request.setAttribute("error", "El nombre es obligatorio y no puede repetirse");
            request.setAttribute("modo", "editar");
            request.setAttribute("marca", new Marca(idMarca, nombre, descripcion, color));
            request.setAttribute("marcas", service.obtenerMarcas());
            request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
            return;
        }

        service.actualizarMarca(idMarca, nombre, descripcion, color);
        request.setAttribute("marcas", service.obtenerMarcas());
        request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
    }

    // Solicita confirmacion antes de eliminar una marca
    private void solicitarEliminarMarca(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idMarca = Long.valueOf(request.getParameter("idMarca"));
        request.setAttribute("confirmarEliminacion", idMarca);
        request.setAttribute("marcas", service.obtenerMarcas());
        request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
    }

    // Confirma o cancela la eliminacion de la marca
    private void confirmarEliminarMarca(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idMarca = Long.valueOf(request.getParameter("idMarca"));
        String opcion = request.getParameter("opcion");

        if ("cancelar".equals(opcion)) {
            request.setAttribute("marcas", service.obtenerMarcas());
            request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
            return;
        }

        boolean tienePlatos = service.tienePlatosAsociados(idMarca);
        List<Marca> marcas;
        if (tienePlatos) {
            request.setAttribute("error", "La marca tiene platos asociados");
        } else {
            service.eliminarMarca(idMarca);
        }
        marcas = service.obtenerMarcas();
        request.setAttribute("marcas", marcas);
        request.getRequestDispatcher("/Views/marcas.jsp").forward(request, response);
    }
}
