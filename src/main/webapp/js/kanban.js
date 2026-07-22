/**
 * Micro-interacciones del tablero Kanban (tablero.jsp). Cada boton de
 * avanzar/retroceder envia un formulario real a PedidoServlet; este script
 * solo deshabilita el boton mientras la pagina recarga, para evitar doble
 * envio accidental.
 */
(function () {
  "use strict";

  document.addEventListener("DOMContentLoaded", function () {
    var forms = document.querySelectorAll("form.card__action");

    forms.forEach(function (form) {
      form.addEventListener("submit", function () {
        var card = form.closest(".ticket-card");
        if (card) {
          card.classList.add("ticket-card--moviendo");
        }
        var boton = form.querySelector("button");
        if (boton) {
          boton.disabled = true;
          boton.classList.add("btn-icon--cargando");
        }
      });
    });
  });
})();
