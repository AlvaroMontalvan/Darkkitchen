package Controller;

import Model.Services.PedidoService;
import Model.Services.PlatoService;
import Model.Services.MarcaService;
import Model.Entities.Pedido;
import Model.Entities.Plato;
import Model.Entities.Marca;
import Model.Entities.Insumo;
import Model.Entities.DetalleReceta;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/tablero")
public class PedidoServlet extends HttpServlet {

    private final PedidoService service = new PedidoService();
    private final PlatoService platoService = new PlatoService();
    private final MarcaService marcaService = new MarcaService();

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
     *  pida la confirmacion o se confirme el retroceso) y delega al metodo
     *  con nombre descriptivo correspondiente. */
    private void ruteador(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String accion = request.getParameter("accion");
        boolean esGet = "GET".equalsIgnoreCase(request.getMethod());

        switch (accion == null ? "" : accion) {
            case "avanzar":
                confirmarAvanzar(request, response);
                break;
            case "retroceder":
                if (esGet) {
                    solicitarRetroceder(request, response);
                } else {
                    confirmarRetroceder(request, response);
                }
                break;
            default:
                ingresarVTablero(request, response);
                break;
        }
    }

    // Ingresar al modulo -> presentar tablero de pedidos
    private void ingresarVTablero(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        cargarTablero(request);
        request.getRequestDispatcher("/Views/tablero.jsp").forward(request, response);
    }

    // Solicita confirmacion antes de retroceder un pedido
    private void solicitarRetroceder(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idPedido = Long.valueOf(request.getParameter("idPedido"));
        request.setAttribute("confirmarRetroceso", idPedido);
        cargarTablero(request);
        request.getRequestDispatcher("/Views/tablero.jsp").forward(request, response);
    }

    // Envia el avance de etapa -> valida y descuenta stock si corresponde
    private void confirmarAvanzar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idPedido = Long.valueOf(request.getParameter("idPedido"));

        Pedido pedidoActual = service.obtenerPedidoPorId(idPedido);
        boolean requiereConsumirStock = service.requiereConsumirStock(pedidoActual);

        if (requiereConsumirStock) {
            List<DetalleReceta> recetaPlato = service.obtenerRecetaDePlato(pedidoActual.getIdPlato());
            List<Insumo> insumosReceta = service.obtenerInsumosDeReceta(recetaPlato);

            boolean stockSuficiente = service.validarStock(recetaPlato, insumosReceta);

            if (!stockSuficiente) {
                request.setAttribute("error", "No hay suficiente stock para preparar este plato");
                cargarTablero(request);
                request.getRequestDispatcher("/Views/tablero.jsp").forward(request, response);
                return;
            }

            service.descontarStock(recetaPlato, insumosReceta);
        }

        service.avanzarPedido(pedidoActual);

        cargarTablero(request);
        request.getRequestDispatcher("/Views/tablero.jsp").forward(request, response);
    }

    // Confirma o cancela el retroceso de etapa -> revierte stock si corresponde
    private void confirmarRetroceder(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long idPedido = Long.valueOf(request.getParameter("idPedido"));
        String opcion = request.getParameter("opcion");

        if ("cancelar".equals(opcion)) {
            cargarTablero(request);
            request.getRequestDispatcher("/Views/tablero.jsp").forward(request, response);
            return;
        }

        Pedido pedidoActual = service.obtenerPedidoPorId(idPedido);
        boolean debeRevertir = service.requiereRevertirStock(pedidoActual);

        if (debeRevertir) {
            List<DetalleReceta> recetaPlato = service.obtenerRecetaDePlato(pedidoActual.getIdPlato());
            List<Insumo> insumosReceta = service.obtenerInsumosDeReceta(recetaPlato);
            service.revertirStock(recetaPlato, insumosReceta);
        }

        service.retrocederPedido(pedidoActual);

        cargarTablero(request);
        request.getRequestDispatcher("/Views/tablero.jsp").forward(request, response);
    }

    /** Carga los pedidos junto con el nombre/marca de cada plato, que el
     *  tablero necesita para pintar las tarjetas (Pedido solo guarda idPlato). */
    private void cargarTablero(HttpServletRequest request) {
        List<Pedido> pedidos = service.obtenerPedidos();
        List<Plato> platos = platoService.obtenerPlatos();
        List<Marca> marcas = marcaService.obtenerMarcas();

        Map<Long, Plato> platosPorId = new HashMap<>();
        for (Plato plato : platos) {
            platosPorId.put(plato.getIdPlato(), plato);
        }
        Map<Long, Marca> marcasPorId = new HashMap<>();
        for (Marca marca : marcas) {
            marcasPorId.put(marca.getIdMarca(), marca);
        }

        request.setAttribute("pedidos", pedidos);
        request.setAttribute("platosPorId", platosPorId);
        request.setAttribute("marcasPorId", marcasPorId);
    }
}
