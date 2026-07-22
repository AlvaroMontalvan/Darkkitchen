/**
 * Listado de platos (platos.jsp): filtro por restaurante + busqueda, popover
 * de receta completa, menu contextual de Editar/Eliminar, y el modal
 * unificado de "Nuevo plato" / "Editar plato" con receta dinamica. Cada envio
 * manda un formulario real a PlatoServlet (accion=crear|editar|eliminar).
 */
(function () {
    "use strict";

    /** La receta ya no deja elegir unidad: siempre usa la del insumo
     *  seleccionado. Este helper solo actualiza el texto informativo junto al
     *  campo Cantidad (ej. "(kg)"), no envia nada al servidor. */
    function actualizarPistaUnidad(fila) {
        var selInsumo = fila.querySelector("select[name='idsInsumos']");
        var pista = fila.querySelector(".unidad-hint");
        if (!selInsumo || !pista) {
            return;
        }
        var opcionInsumo = selInsumo.options[selInsumo.selectedIndex];
        var unidadInsumo = opcionInsumo ? opcionInsumo.getAttribute("data-unidad") : null;
        pista.textContent = unidadInsumo ? "(" + unidadInsumo + ")" : "";
    }

    function posicionarFlotante(panel, boton) {
        var rect = boton.getBoundingClientRect();
        var ancho = panel.offsetWidth;
        var left = Math.max(8, Math.min(rect.right - ancho, window.innerWidth - ancho - 8));
        panel.style.left = left + "px";
        panel.style.top = (rect.bottom + 6) + "px";
    }

    function activarMenuAccionesPlato(abrirEditarFn, eliminarFn) {
        var botones = document.querySelectorAll(".plato-card__menu-btn");
        if (!botones.length) {
            return;
        }
        var menuActual = null;
        var botonActual = null;

        function cerrar() {
            if (menuActual) { menuActual.remove(); menuActual = null; }
            if (botonActual) { botonActual.setAttribute("aria-expanded", "false"); }
            botonActual = null;
        }

        function abrir(boton) {
            if (botonActual === boton) { cerrar(); return; }
            cerrar();
            botonActual = boton;
            boton.setAttribute("aria-expanded", "true");

            var menu = document.createElement("div");
            menu.className = "plato-card__menu-flotante";
            menu.setAttribute("role", "menu");

            var itemEditar = document.createElement("button");
            itemEditar.type = "button";
            itemEditar.className = "plato-card__menu-item";
            itemEditar.setAttribute("role", "menuitem");
            itemEditar.textContent = "Editar";
            itemEditar.addEventListener("click", function () {
                cerrar();
                abrirEditarFn(boton);
            });

            var itemEliminar = document.createElement("button");
            itemEliminar.type = "button";
            itemEliminar.className = "plato-card__menu-item plato-card__menu-item--danger";
            itemEliminar.setAttribute("role", "menuitem");
            itemEliminar.textContent = "Eliminar";
            itemEliminar.addEventListener("click", function () {
                cerrar();
                eliminarFn(boton);
            });

            menu.appendChild(itemEditar);
            menu.appendChild(itemEliminar);
            document.body.appendChild(menu);
            menuActual = menu;
            posicionarFlotante(menu, boton);
        }

        botones.forEach(function (boton) {
            boton.addEventListener("click", function (e) {
                e.stopPropagation();
                abrir(boton);
            });
        });

        document.addEventListener("click", function (e) {
            if (menuActual && !menuActual.contains(e.target) && e.target !== botonActual) {
                cerrar();
            }
        });
        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape") { cerrar(); }
        });
        window.addEventListener("scroll", cerrar, true);
    }

    function activarFiltroRestaurante() {
        var select = document.getElementById("filtro-restaurante");
        var buscador = document.getElementById("buscador-platos");
        var lista = document.getElementById("lista-platos");
        if (!lista) {
            return;
        }
        var sinResultados = document.getElementById("sin-resultados-platos");

        function aplicar() {
            var restauranteId = select ? select.value : "";
            var consulta = buscador ? buscador.value.trim().toLowerCase() : "";
            var tarjetas = lista.querySelectorAll(".plato-card");
            var visibles = 0;
            Array.prototype.forEach.call(tarjetas, function (tarjeta) {
                var coincideRestaurante = !restauranteId || tarjeta.getAttribute("data-restaurante-id") === restauranteId;
                var haystack = tarjeta.getAttribute("data-busqueda") || tarjeta.getAttribute("data-nombre") || "";
                var coincideTexto = !consulta || haystack.indexOf(consulta) !== -1;
                var visible = coincideRestaurante && coincideTexto;
                tarjeta.style.display = visible ? "" : "none";
                if (visible) { visibles += 1; }
            });
            if (sinResultados) {
                sinResultados.hidden = visibles !== 0;
            }
        }

        if (select) { select.addEventListener("change", aplicar); }
        if (buscador) { buscador.addEventListener("input", aplicar); }
        aplicar();
    }

    document.addEventListener("DOMContentLoaded", function () {
        activarFiltroRestaurante();

        var contenedor = document.getElementById("receta-filas");
        var plantilla = document.getElementById("receta-plantilla");
        var botonAgregar = document.getElementById("receta-agregar");
        var formPlato = document.getElementById("form-plato");
        var errorGlobal = formPlato ? formPlato.querySelector(".form__error") : null;

        function actualizarBotonesQuitar() {
            var filas = contenedor.querySelectorAll(".receta__fila");
            filas.forEach(function (fila) {
                var boton = fila.querySelector(".receta__quitar");
                if (boton) {
                    boton.disabled = filas.length <= 1;
                }
            });
        }

        function crearFila(datos) {
            var fila = plantilla.cloneNode(true);
            fila.removeAttribute("id");
            fila.style.display = "";
            var selInsumo = fila.querySelector("select[name='idsInsumos']");
            var inpCantidad = fila.querySelector("input[name='cantidades']");
            [selInsumo, inpCantidad].forEach(function (campo) { campo.disabled = false; });
            if (datos) {
                selInsumo.value = datos.insumoId != null ? datos.insumoId : "";
                inpCantidad.value = datos.cantidad != null ? datos.cantidad : "";
            } else {
                selInsumo.value = "";
                inpCantidad.value = "";
            }
            actualizarPistaUnidad(fila);
            contenedor.appendChild(fila);
            return fila;
        }

        function agregarFilaVacia() {
            crearFila(null);
            actualizarBotonesQuitar();
        }

        function poblarReceta(ingredientes) {
            contenedor.innerHTML = "";
            if (!ingredientes || ingredientes.length === 0) {
                crearFila(null);
            } else {
                ingredientes.forEach(function (ing) { crearFila(ing); });
            }
            actualizarBotonesQuitar();
            if (errorGlobal) { errorGlobal.textContent = ""; }
        }

        if (contenedor && plantilla && botonAgregar) {
            // La deteccion de insumos repetidos (marcarRepetidos) NO se ejecuta
            // aqui ni en el "change" de abajo: el aviso de error solo debe
            // aparecer al presionar "Guardar" (ver el listener de submit),
            // nunca mientras el usuario todavia esta editando la receta.
            contenedor.addEventListener("click", function (e) {
                var boton = e.target.closest(".receta__quitar");
                if (!boton) {
                    return;
                }
                var filas = contenedor.querySelectorAll(".receta__fila");
                if (filas.length > 1) {
                    boton.closest(".receta__fila").remove();
                    actualizarBotonesQuitar();
                }
            });

            contenedor.addEventListener("change", function (e) {
                if (e.target.matches("select[name='idsInsumos']")) {
                    actualizarPistaUnidad(e.target.closest(".receta__fila"));
                }
            });

            botonAgregar.addEventListener("click", agregarFilaVacia);
        }

        // ---------- Modal generico de confirmacion ----------
        var overlayConfirm = document.getElementById("modal-confirm");
        var resumenEl = document.getElementById("modal-resumen");
        var introEl = document.getElementById("modal-intro");
        var gridEl = document.getElementById("modal-resumen-grid");
        var iconoEl = document.getElementById("modal-icono");
        var tituloEl = document.getElementById("modal-titulo");
        var btnConfirmarEl = document.getElementById("modal-confirmar");
        var btnCancelarConfirmEl = document.getElementById("modal-cancelar");
        var formPendiente = null;

        function mostrarConfirmacion(form, opts) {
            opts = opts || {};
            formPendiente = form;
            if (tituloEl) { tituloEl.textContent = opts.titulo || "Confirmar"; }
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
                btnConfirmarEl.textContent = opts.confirmarTexto || "Confirmar";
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

        // ---------- Modal "Nuevo plato" / "Editar plato" ----------
        var overlayPlato = document.getElementById("modal-plato");
        var tituloPlato = document.getElementById("modal-plato-titulo");
        var btnGuardarPlato = document.getElementById("plato-guardar-btn");
        var campoAccion = document.getElementById("plato-accion");
        var campoId = document.getElementById("plato-id");
        var campoNombre = document.getElementById("plato-nombre");
        var campoRestaurante = document.getElementById("plato-restaurante");
        var btnCancelarPlato = document.getElementById("modal-plato-cancelar");
        var btnAbrirNuevo = document.getElementById("btn-abrir-nuevo");

        function abrirModalPlato() {
            if (overlayPlato) { overlayPlato.style.display = "flex"; }
        }
        function cerrarModalPlato() {
            if (overlayPlato) { overlayPlato.style.display = "none"; }
        }

        function abrirNuevo(nombrePrevio, idMarcaPrevia, recetaPrevia, mensajeError) {
            if (campoAccion) { campoAccion.value = "crear"; }
            if (campoId) { campoId.value = ""; }
            if (campoNombre) { campoNombre.value = nombrePrevio || ""; }
            if (campoRestaurante) { campoRestaurante.value = idMarcaPrevia || ""; }
            if (tituloPlato) { tituloPlato.textContent = "Nuevo plato"; }
            if (btnGuardarPlato) { btnGuardarPlato.textContent = "Guardar"; }
            poblarReceta(recetaPrevia || null);
            if (errorGlobal) { errorGlobal.textContent = mensajeError || ""; }
            abrirModalPlato();
        }

        function abrirEditar(boton, mensajeError) {
            if (campoAccion) { campoAccion.value = "editar"; }
            if (campoId) { campoId.value = boton.getAttribute("data-id"); }
            if (campoNombre) { campoNombre.value = boton.getAttribute("data-nombre"); }
            if (campoRestaurante) { campoRestaurante.value = boton.getAttribute("data-restaurante-id"); }
            if (tituloPlato) { tituloPlato.textContent = "Editar plato"; }
            if (btnGuardarPlato) { btnGuardarPlato.textContent = "Guardar cambios"; }
            var ingredientes = [];
            try {
                ingredientes = JSON.parse(boton.getAttribute("data-ingredientes") || "[]");
            } catch (err) {
                ingredientes = [];
            }
            poblarReceta(ingredientes);
            if (errorGlobal) { errorGlobal.textContent = mensajeError || ""; }
            abrirModalPlato();
        }

        if (btnAbrirNuevo) { btnAbrirNuevo.addEventListener("click", function () { abrirNuevo(); }); }
        if (btnCancelarPlato) { btnCancelarPlato.addEventListener("click", cerrarModalPlato); }
        if (overlayPlato) {
            overlayPlato.addEventListener("click", function (e) {
                if (e.target === overlayPlato) { cerrarModalPlato(); }
            });
        }

        // El formulario ya no valida nada del lado del cliente: se envia
        // siempre tal cual, y es PlatoServlet/PlatoService quien valida
        // (nombre, insumos duplicados, cantidades). Si algo falla, el
        // servidor reenvia el error y el modal se reabre con lo que la
        // persona escribio (ver el bloque de reapertura mas abajo).

        // ---------- Eliminar plato ----------
        var formEliminar = document.getElementById("form-eliminar-plato");
        var campoEliminarId = document.getElementById("eliminar-plato-id");
        function accionEliminar(boton) {
            var id = boton.getAttribute("data-id");
            var nombre = boton.getAttribute("data-nombre") || "este plato";
            if (campoEliminarId) { campoEliminarId.value = id; }
            mostrarConfirmacion(formEliminar, {
                titulo: "Eliminar plato",
                intro: "Esta acción no se puede deshacer.",
                campos: [{ clave: "Plato", valor: nombre }],
                confirmarTexto: "Eliminar",
                confirmarClase: "btn--danger"
            });
        }

        activarMenuAccionesPlato(abrirEditar, accionEliminar);

        // El servidor puede pedir abrir un modal ya precargado: por accion=crear/editar
        // (GET, formulario en blanco o con los datos actuales), o porque PlatoServlet
        // rechazo un envio invalido y reenvia el mismo request (con sus parametros
        // originales intactos, por ser forward y no redirect) junto con el mensaje
        // de error -- en ese caso el modal se reabre con lo que la persona ya
        // habia escrito, no en blanco.
        if (window.__platoReabrirCrear) {
            var datosCrear = window.__platoReabrirCrear;
            abrirNuevo(datosCrear.nombre, datosCrear.idMarca, datosCrear.receta, window.__platoError);
        } else if (window.__platoReabrirEditar) {
            var datosEditar = window.__platoReabrirEditar;
            abrirEditar({
                getAttribute: function (attr) {
                    var mapa = { "data-id": datosEditar.id, "data-nombre": datosEditar.nombre, "data-restaurante-id": datosEditar.idMarca, "data-ingredientes": JSON.stringify(datosEditar.receta) };
                    return mapa[attr];
                }
            }, window.__platoError);
        } else if (window.__platoAbrirCrear) {
            abrirNuevo();
        } else if (window.__platoEditar) {
            var datos = window.__platoEditar;
            abrirEditar({
                getAttribute: function (attr) {
                    var mapa = { "data-id": datos.id, "data-nombre": datos.nombre, "data-restaurante-id": datos.idMarca, "data-ingredientes": JSON.stringify(datos.receta) };
                    return mapa[attr];
                }
            });
        }
    });
})();
