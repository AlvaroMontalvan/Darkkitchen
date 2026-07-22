package Controller;

import Model.Services.PlatoService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/platos")
public class PlatoServlet extends HttpServlet {

    private final PlatoService service = new PlatoService();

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
                    solicitarCrearPlato(request, response);
                } else {
                    confirmarCrearPlato(request, response);
                }
                break;
            case "editar":
                if (esGet) {
                    solicitarEditarPlato(request, response);
                } else {
                    confirmarEditarPlato(request, response);
                }
                break;
            case "eliminar":
                if (esGet) {
                    solicitarEliminarPlato(request, response);
                } else {
                    confirmarEliminarPlato(request, response);
                }
                break;
            default:
                ingresarVPlatos(request, response);
                break;
        }
    }

    // Ingresar al modulo -> presentar lista de platos
    private void ingresarVPlatos(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        cargarListado(request);
        request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
    }

    // Solicita el formulario en blanco para crear un plato
    private void solicitarCrearPlato(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("modo", "crear");
        cargarListado(request);
        request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
    }

    // Envia nombre, marca y receta del formulario -> valida y crea el plato
    private void confirmarCrearPlato(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String nombre = request.getParameter("nombre");
        Long idMarca = parseLongOrNull(request.getParameter("idMarca"));
        List<Long> idsInsumos = parseLongs(request.getParameterValues("idsInsumos"));
        List<Double> cantidades = parseDoubles(request.getParameterValues("cantidades"));
        boolean nombreValido = idMarca != null && service.validarNombre(nombre, idMarca);
        boolean sinDuplicados = !idsInsumos.contains(null) && service.validarInsumosNoDuplicados(idsInsumos);
        boolean cantidadesValidas = service.validarCantidades(idsInsumos, cantidades);

        if (!nombreValido || !sinDuplicados || !cantidadesValidas) {
            request.setAttribute("error", "Nombre vacío o repetido en esta marca, insumo duplicado, o sin insumos válidos con cantidad mayor a cero");
            request.setAttribute("modo", "crear");
            cargarListado(request);
            request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
            return;
        }

        service.crearPlato(nombre, idMarca, idsInsumos, cantidades);
        cargarListado(request);
        request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
    }

    // Solicita el formulario con los datos actuales del plato a editar
    private void solicitarEditarPlato(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idPlato = Long.valueOf(request.getParameter("idPlato"));
        request.setAttribute("plato", service.obtenerPlatoPorId(idPlato));
        cargarListado(request);
        request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
    }

    // Envia los cambios del formulario -> valida y actualiza el plato
    private void confirmarEditarPlato(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idPlato = Long.valueOf(request.getParameter("idPlato"));
        String nombre = request.getParameter("nombre");
        Long idMarca = parseLongOrNull(request.getParameter("idMarca"));
        List<Long> idsInsumos = parseLongs(request.getParameterValues("idsInsumos"));
        List<Double> cantidades = parseDoubles(request.getParameterValues("cantidades"));

        // Mismo resguardo que al crear: idMarca/idsInsumos pueden llegar
        // vacios o mal escritos ahora que no hay validacion de navegador.
        boolean nombreValido = idMarca != null && service.validarNombre(nombre, idMarca, idPlato);
        boolean sinDuplicados = nombreValido && !idsInsumos.contains(null) && service.validarInsumosNoDuplicados(idsInsumos);
        boolean cantidadesValidas = sinDuplicados && service.validarCantidades(idsInsumos, cantidades);

        if (!nombreValido || !sinDuplicados || !cantidadesValidas) {
            request.setAttribute("error", "Nombre vacío o repetido en esta marca, insumo duplicado, o sin insumos válidos con cantidad mayor a cero");
            cargarListado(request);
            request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
            return;
        }

        service.actualizarPlato(idPlato, nombre, idMarca, idsInsumos, cantidades);
        cargarListado(request);
        request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
    }

    // Solicita confirmacion antes de eliminar un plato
    private void solicitarEliminarPlato(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idPlato = Long.valueOf(request.getParameter("idPlato"));
        request.setAttribute("confirmarEliminacion", idPlato);
        cargarListado(request);
        request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
    }

    // Confirma o cancela la eliminacion del plato
    private void confirmarEliminarPlato(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idPlato = Long.valueOf(request.getParameter("idPlato"));
        String opcion = request.getParameter("opcion");

        if (!"cancelar".equals(opcion)) {
            service.eliminarPlato(idPlato);
        }
        cargarListado(request);
        request.getRequestDispatcher("/Views/platos.jsp").forward(request, response);
    }

    /** Carga los platos junto con las marcas e insumos que la vista necesita
     *  para mostrar nombres (no solo ids) y poblar los combos de los modales. */
    private void cargarListado(HttpServletRequest request) {
        request.setAttribute("platos", service.obtenerPlatos());
        request.setAttribute("marcas", service.obtenerMarcas());
        request.setAttribute("insumos", service.obtenerInsumos());
    }

    /** Convierte a Long o devuelve null si viene vacio/invalido, en vez de
     *  lanzar NumberFormatException: el navegador ya no bloquea el envio de
     *  campos vacios o mal escritos, asi que el servidor tiene que poder
     *  recibirlos sin reventar y dejar que la validacion los rechace. */
    private Long parseLongOrNull(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double parseDoubleOrNull(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private List<Long> parseLongs(String[] valores) {
        List<Long> resultado = new ArrayList<>();
        if (valores == null) {
            return resultado;
        }
        for (String valor : valores) {
            resultado.add(parseLongOrNull(valor));
        }
        return resultado;
    }

    private List<Double> parseDoubles(String[] valores) {
        List<Double> resultado = new ArrayList<>();
        if (valores == null) {
            return resultado;
        }
        for (String valor : valores) {
            resultado.add(parseDoubleOrNull(valor));
        }
        return resultado;
    }
}
