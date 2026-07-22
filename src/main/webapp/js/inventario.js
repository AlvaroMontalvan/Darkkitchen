/**
 * Inventario de bodega (insumos.jsp). Filtro de texto + nivel de stock,
 * modal de "Crear insumo" y modal unificado de "Editar insumo", baja de
 * insumo con confirmacion, y acciones rapidas de +/- stock. Cada envio manda
 * un formulario real a InsumoServlet (accion=crear|editar|eliminar|movimiento).
 */
(function () {
    "use strict";

    function validarCantidad(valor, soloEntero) {
        if (valor === null || valor.trim() === "") {
            return { ok: false, msg: soloEntero ? "Ingrese un numero entero positivo valido" : "Ingrese un numero positivo valido" };
        }
        var patron = soloEntero ? /^\d+$/ : /^\d+(\.\d+)?$/;
        if (!patron.test(valor.trim())) {
            return { ok: false, msg: soloEntero ? "Ingrese un numero entero positivo valido" : "Ingrese un numero positivo valido" };
        }
        if (!(Number(valor) > 0)) {
            return { ok: false, msg: soloEntero ? "La cantidad debe ser un numero entero positivo mayor a cero" : "La cantidad debe ser mayor a cero" };
        }
        return { ok: true };
    }

    function activarFiltrosGrid() {
        var grid = document.getElementById("insumos-grid");
        var input = document.getElementById("filtro-insumo");
        var pills = document.querySelectorAll("#filtros-stock .filtro-pill");
        var sinResultados = document.getElementById("sin-resultados");
        if (!grid) {
            return;
        }
        var consulta = "";
        var filtroActivo = "todos";

        function aplicar() {
            var tarjetas = grid.querySelectorAll(".insumo-card");
            var visibles = 0;
            Array.prototype.forEach.call(tarjetas, function (tarjeta) {
                var coincideEstado = filtroActivo === "todos" || tarjeta.getAttribute("data-estado") === filtroActivo;
                var nombre = tarjeta.getAttribute("data-nombre") || "";
                var coincideTexto = consulta === "" || nombre.indexOf(consulta) !== -1;
                var visible = coincideEstado && coincideTexto;
                tarjeta.style.display = visible ? "" : "none";
                if (visible) { visibles += 1; }
            });
            if (sinResultados) {
                sinResultados.hidden = visibles !== 0;
            }
        }

        if (input) {
            input.addEventListener("input", function () {
                consulta = input.value.trim().toLowerCase();
                aplicar();
            });
        }

        pills.forEach(function (pill) {
            pill.addEventListener("click", function () {
                pills.forEach(function (p) { p.classList.remove("is-on"); });
                pill.classList.add("is-on");
                filtroActivo = pill.getAttribute("data-filtro");
                aplicar();
            });
        });

        aplicar();
    }

    function cablearModalSimple(overlayId, abrirId, cancelarId) {
        var overlay = document.getElementById(overlayId);
        var abrir = document.getElementById(abrirId);
        var cancelar = document.getElementById(cancelarId);
        if (!overlay) {
            return;
        }
        if (abrir) {
            abrir.addEventListener("click", function () {
                overlay.style.display = "flex";
            });
        }
        if (cancelar) {
            cancelar.addEventListener("click", function () {
                overlay.style.display = "none";
            });
        }
        overlay.addEventListener("click", function (e) {
            if (e.target === overlay) { overlay.style.display = "none"; }
        });
    }

    function activarAccionesRapidasStock() {
        var overlayAgregar = document.getElementById("modal-agregar-stock");
        var overlayReducir = document.getElementById("modal-reducir-stock");

        function abrirModalStock(overlay, boton) {
            if (!overlay) {
                return;
            }
            var insumoIdInput = overlay.querySelector("input[name='idInsumo']");
            var nombreDisplay = overlay.querySelector(".modal__insumo-nombre");
            var cantidad = overlay.querySelector("input[name='cantidad']");
            var errorBox = overlay.querySelector(".form__error");
            var pistaUnidad = overlay.querySelector(".unidad-hint");
            var pistaStock = overlay.querySelector(".stock-disponible-hint");

            var id = boton.getAttribute("data-id");
            var nombre = boton.getAttribute("data-nombre") || "";
            var unidad = boton.getAttribute("data-unidad") || "";
            var stock = boton.getAttribute("data-stock");

            if (insumoIdInput) { insumoIdInput.value = id; }
            if (nombreDisplay) {
                nombreDisplay.textContent = nombre;
                nombreDisplay.setAttribute("data-unidad", unidad);
                if (stock !== null) {
                    nombreDisplay.setAttribute("data-stock", stock);
                } else {
                    nombreDisplay.removeAttribute("data-stock");
                }
            }
            if (pistaUnidad) { pistaUnidad.textContent = unidad ? "(" + unidad + ")" : ""; }
            if (pistaStock) { pistaStock.textContent = (stock !== null) ? "Stock disponible: " + Number(stock) + " " + unidad : ""; }
            if (errorBox) { errorBox.textContent = ""; }
            if (cantidad) { cantidad.value = ""; }
            overlay.style.display = "flex";
            if (cantidad) { cantidad.focus(); }
        }

        document.querySelectorAll(".insumo-card__stock-btn--add").forEach(function (boton) {
            boton.addEventListener("click", function () {
                abrirModalStock(overlayAgregar, boton);
            });
        });
        document.querySelectorAll(".insumo-card__stock-btn--reduce").forEach(function (boton) {
            boton.addEventListener("click", function () {
                abrirModalStock(overlayReducir, boton);
            });
        });
    }

    document.addEventListener("DOMContentLoaded", function () {
        activarFiltrosGrid();
        activarAccionesRapidasStock();

        cablearModalSimple("modal-agregar-stock", null, "modal-agregar-cancelar");
        cablearModalSimple("modal-reducir-stock", null, "modal-reducir-cancelar");
        cablearModalSimple("modal-crear-insumo", "btn-abrir-crear", "modal-crear-cancelar");
        cablearModalSimple("modal-editar-insumo", null, "modal-editar-cancelar");

        // ---------- Modal de confirmacion generico ----------
        var overlayConfirm = document.getElementById("modal-confirm");
        var resumenEl = document.getElementById("modal-resumen");
        var tituloEl = document.getElementById("modal-titulo");
        var btnConfirmarEl = document.getElementById("modal-confirmar");
        var btnCancelarConfirmEl = document.getElementById("modal-cancelar");
        var formPendiente = null;

        var introEl = document.getElementById("modal-intro");
        var gridEl = document.getElementById("modal-resumen-grid");
        var iconoEl = document.getElementById("modal-icono");

        function mostrarConfirmacion(form, opts) {
            opts = opts || {};
            formPendiente = form;
            if (tituloEl) { tituloEl.textContent = opts.titulo || form.getAttribute("data-titulo") || "Confirmar"; }

            var esDanger = opts.confirmarClase === "btn--danger";
            if (iconoEl) {
                iconoEl.classList.toggle("modal__icono--danger", esDanger);
                iconoEl.innerHTML = esDanger ? "&#10005;" : "&#10003;";
            }

            if (gridEl) {
                gridEl.innerHTML = "";
                gridEl.hidden = !opts.campos;
                if (opts.campos) {
                    opts.campos.forEach(function (campo) {
                        var clave = document.createElement("span");
                        clave.className = "modal__resumen-clave";
                        clave.textContent = campo.clave;
                        var valor = document.createElement("span");
                        valor.className = "modal__resumen-valor";
                        valor.textContent = campo.valor;
                        gridEl.appendChild(clave);
                        gridEl.appendChild(valor);
                    });
                }
            }
            if (introEl) {
                introEl.hidden = !opts.campos;
                introEl.textContent = opts.intro || "Por favor, verifica los datos antes de guardar:";
            }
            if (resumenEl) {
                resumenEl.hidden = !!opts.campos;
                resumenEl.textContent = opts.campos ? "" : (opts.resumen || "");
            }

            if (btnConfirmarEl) {
                btnConfirmarEl.textContent = opts.confirmarTexto || form.getAttribute("data-confirmar") || "Confirmar";
                btnConfirmarEl.classList.remove("btn--ok", "btn--danger", "btn--warn");
                btnConfirmarEl.classList.add(opts.confirmarClase || "btn--ok");
            }
            if (overlayConfirm) { overlayConfirm.style.display = "flex"; }
        }

        function cerrarConfirmacion() {
            if (overlayConfirm) { overlayConfirm.style.display = "none"; }
            formPendiente = null;
        }

        if (btnConfirmarEl) {
            btnConfirmarEl.addEventListener("click", function () {
                if (formPendiente) { formPendiente.submit(); }
            });
        }
        if (btnCancelarConfirmEl) { btnCancelarConfirmEl.addEventListener("click", cerrarConfirmacion); }
        if (overlayConfirm) {
            overlayConfirm.addEventListener("click", function (e) {
                if (e.target === overlayConfirm) { cerrarConfirmacion(); }
            });
        }

        // ---------- Formularios de stock (añadir / reducir) ----------
        var forms = document.querySelectorAll("form.form--confirmable");
        Array.prototype.forEach.call(forms, function (form) {
            var insumoIdInput = form.querySelector("input[name='idInsumo']");
            var nombreDisplay = form.querySelector(".modal__insumo-nombre");
            var cantidad = form.querySelector("input[name='cantidad']");
            var errorBox = form.querySelector(".form__error");
            var soloEntero = form.getAttribute("data-entero") === "true";

            function unidadSeleccionada() {
                return (nombreDisplay && nombreDisplay.getAttribute("data-unidad")) || "";
            }

            form.addEventListener("submit", function (e) {
                e.preventDefault();
                if (!insumoIdInput || !insumoIdInput.value) {
                    if (errorBox) { errorBox.textContent = "No se identificó el insumo. Cierra el modal e inténtalo de nuevo."; }
                    return;
                }
                var res = validarCantidad(cantidad.value, soloEntero);
                if (!res.ok) {
                    if (errorBox) { errorBox.textContent = res.msg; }
                    return;
                }
                if (unidadSeleccionada() === "unidades" && !/^\d+$/.test(cantidad.value.trim())) {
                    if (errorBox) { errorBox.textContent = "La cantidad en unidades debe ser un numero entero"; }
                    return;
                }
                var stockDisponible = nombreDisplay ? nombreDisplay.getAttribute("data-stock") : null;
                if (stockDisponible !== null && stockDisponible !== "" && Number(cantidad.value) > Number(stockDisponible)) {
                    if (errorBox) {
                        errorBox.textContent = "La cantidad a reducir excede el stock disponible ("
                            + Number(stockDisponible) + " " + unidadSeleccionada() + ")";
                    }
                    return;
                }
                if (errorBox) { errorBox.textContent = ""; }
                form.submit();
            });
        });

        // ---------- Crear insumo ----------
        var formCrear = document.getElementById("form-crear-insumo");
        if (formCrear) {
            formCrear.addEventListener("submit", function (e) {
                if (!formCrear.checkValidity()) {
                    e.preventDefault();
                    formCrear.reportValidity();
                }
            });
        }

        // ---------- Editar insumo ----------
        var formEditar = document.getElementById("form-editar-insumo");
        var overlayEditar = document.getElementById("modal-editar-insumo");
        if (formEditar) {
            formEditar.addEventListener("submit", function (e) {
                if (!formEditar.checkValidity()) {
                    e.preventDefault();
                    formEditar.reportValidity();
                }
            });
        }

        // El servidor puede pedir abrir un modal ya precargado (accion=crear/editar por GET, o tras un error de validacion).
        var overlayCrear = document.getElementById("modal-crear-insumo");
        if (window.__insumoAbrirCrear && overlayCrear) {
            overlayCrear.style.display = "flex";
        }
        if (window.__insumoEditar && overlayEditar) {
            document.getElementById("editar-id").value = window.__insumoEditar.id;
            document.getElementById("editar-nombre").value = window.__insumoEditar.nombre;
            document.getElementById("editar-unidad").value = window.__insumoEditar.unidad;
            document.getElementById("editar-minimo").value = window.__insumoEditar.minimo;
            overlayEditar.style.display = "flex";
        }

        document.querySelectorAll(".insumo-card__editar").forEach(function (boton) {
            boton.addEventListener("click", function () {
                document.getElementById("editar-id").value = boton.getAttribute("data-id");
                document.getElementById("editar-nombre").value = boton.getAttribute("data-nombre");
                document.getElementById("editar-unidad").value = boton.getAttribute("data-unidad");
                document.getElementById("editar-minimo").value = boton.getAttribute("data-minimo");
                if (overlayEditar) { overlayEditar.style.display = "flex"; }
            });
        });

        // ---------- Eliminar insumo ----------
        document.querySelectorAll(".insumo-card__eliminar").forEach(function (boton) {
            boton.addEventListener("click", function () {
                var id = boton.getAttribute("data-id");
                var nombre = boton.getAttribute("data-nombre") || "este insumo";
                document.getElementById("envio-eliminar-id").value = id;
                mostrarConfirmacion(document.getElementById("form-envio-eliminar"), {
                    titulo: "Eliminar insumo",
                    intro: "Esta acción no se puede deshacer.",
                    campos: [{ clave: "Insumo", valor: nombre }],
                    confirmarTexto: "Eliminar",
                    confirmarClase: "btn--danger"
                });
            });
        });
    });
})();
