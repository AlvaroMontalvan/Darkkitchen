package Controller;

import Model.Services.DisponibilidadService;
import Model.Services.MarcaService;
import Model.Entities.Plato;
import Model.Entities.Insumo;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/disponibilidad")
public class DisponibilidadServlet extends HttpServlet {

    private final DisponibilidadService service = new DisponibilidadService();
    private final MarcaService marcaService = new MarcaService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ruteador(request, response);
    }

    /** Unico punto de entrada para doGet: interpreta "accion" y delega al
     *  metodo con nombre descriptivo correspondiente. CU-04 es de solo
     *  consulta, no tiene doPost. */
    private void ruteador(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accion = request.getParameter("accion");

        switch (accion == null ? "" : accion) {
            case "detalle":
                verDetallePlato(request, response);
                break;
            case "filtrar":
                filtrarPlatos(request, response);
                break;
            default:
                ingresarVDisponibilidad(request, response);
                break;
        }
    }

    // Ingresar al modulo -> presentar lista de platos (disponible/bloqueado)
    private void ingresarVDisponibilidad(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        List<Plato> listaPlatos = service.obtenerPlatosConReceta();
        List<Insumo> listaInsumos = service.obtenerInsumos();
        Map<Long, String> estadosPlatos = service.calcularDisponibilidad(listaPlatos, listaInsumos);

        request.setAttribute("platos", listaPlatos);
        request.setAttribute("estados", estadosPlatos);
        request.setAttribute("marcas", marcaService.obtenerMarcas());
        request.getRequestDispatcher("/Views/disponibilidad.jsp").forward(request, response);
    }

    // Solicita el detalle de insumos faltantes de un plato bloqueado
    private void verDetallePlato(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idPlato = Long.valueOf(request.getParameter("idPlato"));
        request.setAttribute("faltantes", service.obtenerInsumosFaltantes(idPlato));

        List<Plato> listaPlatos = service.obtenerPlatosConReceta();
        List<Insumo> listaInsumos = service.obtenerInsumos();
        request.setAttribute("platos", listaPlatos);
        request.setAttribute("estados", service.calcularDisponibilidad(listaPlatos, listaInsumos));
        request.setAttribute("marcas", marcaService.obtenerMarcas());
        request.getRequestDispatcher("/Views/disponibilidad.jsp").forward(request, response);
    }

    // Filtra el listado por marca y/o estado de disponibilidad
    private void filtrarPlatos(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idMarcaParam = request.getParameter("idMarca");
        Long idMarca = (idMarcaParam == null || idMarcaParam.isEmpty()) ? null : Long.valueOf(idMarcaParam);
        String estado = request.getParameter("estado");

        List<Plato> listaPlatosActualizada = service.obtenerPlatosConReceta();
        List<Insumo> listaInsumosActualizada = service.obtenerInsumos();
        Map<Long, String> estadosPlatos = service.calcularDisponibilidad(listaPlatosActualizada, listaInsumosActualizada);
        List<Plato> platosFiltrados = service.filtrarPlatos(listaPlatosActualizada, estadosPlatos, idMarca, estado);

        request.setAttribute("platos", platosFiltrados);
        request.setAttribute("estados", estadosPlatos);
        request.setAttribute("marcas", marcaService.obtenerMarcas());
        request.getRequestDispatcher("/Views/disponibilidad.jsp").forward(request, response);
    }
}
