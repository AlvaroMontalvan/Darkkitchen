/**
 * Disponibilidad del turno (disponibilidad.jsp): combina la busqueda por
 * nombre con el filtro rapido por estado y por restaurante sobre las
 * tarjetas de plato. El detalle de insumos faltantes de un plato bloqueado
 * se resuelve navegando a accion=detalle (ver enlace de alerta en la
 * tarjeta), sin AJAX.
 */
(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", function () {
        if (window.activarFiltrosMenu) {
            window.activarFiltrosMenu({ buscadorId: "buscador-disponibilidad", selectMarcaId: "filtro-marca-disponibilidad" });
        }
    });
})();
