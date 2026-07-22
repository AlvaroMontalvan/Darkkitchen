package Controller;

import Model.Services.InsumoService;
import Model.Entities.Insumo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/insumos")
public class InsumoServlet extends HttpServlet {

    private final InsumoService service = new InsumoService();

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
            case "movimiento":
                if (esGet) {
                    solicitarMovimiento(request, response);
                } else {
                    confirmarMovimiento(request, response);
                }
                break;
            case "crear":
                if (esGet) {
                    solicitarCrearInsumo(request, response);
                } else {
                    confirmarCrearInsumo(request, response);
                }
                break;
            case "editar":
                if (esGet) {
                    solicitarEditarInsumo(request, response);
                } else {
                    confirmarEditarInsumo(request, response);
                }
                break;
            case "eliminar":
                if (esGet) {
                    solicitarEliminarInsumo(request, response);
                } else {
                    confirmarEliminarInsumo(request, response);
                }
                break;
            default:
                ingresarVInsumos(request, response);
                break;
        }
    }

    // Ingresar al modulo -> presentar lista de insumos con sus estados de stock
    private void ingresarVInsumos(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        listarConEstados(request);
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    // Solicita el formulario de movimiento de stock (entrada/reduccion)
    private void solicitarMovimiento(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("modo", "movimiento");
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    // Envia el movimiento -> valida (si es reduccion) y actualiza el stock
    private void confirmarMovimiento(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idInsumo = Long.valueOf(request.getParameter("idInsumo"));
        String tipoMovimiento = request.getParameter("tipoMovimiento");
        Double cantidad = Double.valueOf(request.getParameter("cantidad"));

        Insumo insumoActual = service.obtenerInsumoPorId(idInsumo);

        if ("reduccion".equals(tipoMovimiento)) {
            boolean esValido = service.validarReduccion(insumoActual, cantidad);
            if (!esValido) {
                request.setAttribute("error", "La cantidad a reducir supera el stock disponible (" + insumoActual.getStockActual() + ")");
                listarConEstados(request);
                request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
                return;
            }
        }

        service.actualizarStock(insumoActual, tipoMovimiento, cantidad);
        listarConEstados(request);
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    // Solicita el formulario en blanco para registrar un insumo nuevo
    private void solicitarCrearInsumo(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("modo", "crear");
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    // Envia los datos del formulario -> valida y crea el insumo
    private void confirmarCrearInsumo(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String nombre = request.getParameter("nombre");
        String unidadMedida = request.getParameter("unidadMedida");
        Double stockMinimo = Double.valueOf(request.getParameter("stockMinimo"));
        Double stockInicial = Double.valueOf(request.getParameter("stockInicial"));

        boolean esValido = service.validarNombre(nombre);
        if (!esValido) {
            request.setAttribute("error", "El nombre es obligatorio y no puede repetirse");
            request.setAttribute("modo", "crear");
            request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
            return;
        }

        service.crearInsumo(nombre, unidadMedida, stockMinimo, stockInicial);
        listarConEstados(request);
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    // Solicita el formulario con los datos actuales del insumo a editar
    private void solicitarEditarInsumo(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idInsumo = Long.valueOf(request.getParameter("idInsumo"));
        Insumo insumoActual = service.obtenerInsumoPorId(idInsumo);
        request.setAttribute("insumo", insumoActual);
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    // Envia los cambios del formulario -> valida y actualiza el insumo
    private void confirmarEditarInsumo(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idInsumo = Long.valueOf(request.getParameter("idInsumo"));
        String nombre = request.getParameter("nombre");
        String unidadMedida = request.getParameter("unidadMedida");
        Double stockMinimo = Double.valueOf(request.getParameter("stockMinimo"));

        boolean esValido = service.validarNombre(nombre, idInsumo);
        if (!esValido) {
            request.setAttribute("error", "El nombre es obligatorio y no puede repetirse");
            request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
            return;
        }

        service.actualizarInsumo(idInsumo, nombre, unidadMedida, stockMinimo);
        listarConEstados(request);
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    // Solicita confirmacion antes de eliminar un insumo
    private void solicitarEliminarInsumo(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idInsumo = Long.valueOf(request.getParameter("idInsumo"));
        request.setAttribute("confirmarEliminacion", idInsumo);
        listarConEstados(request);
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    // Confirma o cancela la eliminacion del insumo
    private void confirmarEliminarInsumo(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idInsumo = Long.valueOf(request.getParameter("idInsumo"));
        String opcion = request.getParameter("opcion");

        if ("cancelar".equals(opcion)) {
            listarConEstados(request);
            request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
            return;
        }

        boolean estaUsado = service.estaUsadoEnReceta(idInsumo);
        if (estaUsado) {
            request.setAttribute("error", "El insumo está utilizado en una receta");
        } else {
            service.eliminarInsumo(idInsumo);
        }
        listarConEstados(request);
        request.getRequestDispatcher("/Views/insumos.jsp").forward(request, response);
    }

    private void listarConEstados(HttpServletRequest request) {
        List<Insumo> listaInsumos = service.obtenerInsumos();
        Map<Long, String> estadosInsumos = service.calcularEstadosInsumos(listaInsumos);
        request.setAttribute("insumos", listaInsumos);
        request.setAttribute("estados", estadosInsumos);
    }
}
