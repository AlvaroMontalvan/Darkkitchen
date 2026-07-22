<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inventario de bodega | Dark Kitchen</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/inventario.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/toast.css">
    <style>
        .form__error { color: var(--error, #ef4444); font-size: .82rem; min-height: 1em; }
        .modal-overlay {
            display: none; position: fixed; inset: 0; z-index: 50;
            background: rgba(2, 6, 12, .6);
            align-items: center; justify-content: center; padding: 1rem;
        }
        .modal {
            width: 100%; max-width: 400px;
            background: var(--surface); color: var(--text);
            border: 1px solid var(--border); border-radius: var(--radius, 14px);
            box-shadow: var(--shadow); padding: 1.3rem 1.4rem;
            max-height: 90vh; overflow-y: auto;
        }
        .modal h3 { margin: 0 0 .2rem; font-size: 1.1rem; }
        .modal p.hint { margin: 0 0 1rem; color: var(--muted); font-size: .82rem; }
        .modal .form { gap: .7rem; }
        .modal__acciones { display: flex; gap: .6rem; justify-content: flex-end; margin-top: .3rem; }
        .modal__acciones .btn { min-width: 96px; }
        .btn--ghost { background: transparent; border: 1px solid var(--border); color: var(--text); }
        .modal__cabecera { display: flex; align-items: center; gap: .6rem; }
        .modal__cabecera h3 { margin: 0; }
        .modal__icono {
            flex-shrink: 0; display: inline-flex; align-items: center; justify-content: center;
            width: 32px; height: 32px; border-radius: 50%;
            background: rgba(34, 197, 94, .14); color: var(--ok); font-size: 1rem; font-weight: 800;
        }
        .modal__icono--danger { background: rgba(239, 68, 68, .14); color: var(--error); }
        .modal__resumen-grid {
            display: grid; grid-template-columns: max-content 1fr;
            gap: .55rem 1.1rem;
            background: var(--surface-2); border: 1px solid var(--border);
            border-radius: 10px; padding: .9rem 1rem; margin: 0 0 1rem;
        }
        .modal__resumen-grid[hidden] { display: none; }
        .modal__resumen-clave {
            color: var(--muted); font-size: .76rem; font-weight: 600;
            text-transform: uppercase; letter-spacing: .02em;
            align-self: center; white-space: nowrap;
        }
        .modal__resumen-valor { color: #fff; font-weight: 700; font-size: .88rem; overflow-wrap: break-word; align-self: center; }
        .modal__resumen { margin: 0 0 .3rem; color: var(--muted); font-size: .9rem; line-height: 1.5; }
    </style>
</head>
<body>
<header class="topbar">
    <div class="topbar__brand">
        <span class="topbar__logo"></span>
        <span class="topbar__name">Dark&nbsp;Kitchen</span>
    </div>
    <div class="topbar__right">
        <div class="vista" role="group" aria-label="Cambiar vista de rol">
            <span class="vista__label">Vista</span>
            <a class="vista__pill" href="${pageContext.request.contextPath}/tablero">Cocinero</a>
            <a class="vista__pill is-on" href="${pageContext.request.contextPath}/insumos">Admin.&nbsp;bodega</a>
            <a class="vista__pill" href="${pageContext.request.contextPath}/marcas">Administrador</a>
        </div>
        <button type="button" id="toggle-tema" class="toggle" aria-pressed="false">&#9790;&nbsp;Modo oscuro</button>
    </div>
</header>
<nav class="tabsbar" aria-label="Secciones disponibles">
    <a class="tab is-on" href="${pageContext.request.contextPath}/insumos">Inventario</a>
</nav>

<main class="inv-main inv-main--grid">
    <section class="panel">
    <c:if test="${not empty error}">
        <p style="color:var(--error,#ef4444);font-weight:600;margin:0 0 .8rem;">${error}</p>
    </c:if>
    <div class="inv-toolbar">
        <div class="inv-toolbar__buscar">
            <div class="buscador">
                <input type="text" id="filtro-insumo" class="input-filtro"
                       placeholder="Buscar insumo por nombre..." aria-label="Buscar insumo">
            </div>
            <div class="filtros-stock" id="filtros-stock" role="group" aria-label="Filtrar por nivel de stock">
                <button type="button" class="filtro-pill is-on" data-filtro="todos">Todos</button>
                <button type="button" class="filtro-pill filtro-pill--rojo" data-filtro="SIN_STOCK">
                    <span class="status-dot status-dot--rojo"></span>Sin stock
                </button>
                <button type="button" class="filtro-pill filtro-pill--amarillo" data-filtro="BAJO_MINIMO">
                    <span class="status-dot status-dot--amarillo"></span>Bajo el mínimo
                </button>
                <button type="button" class="filtro-pill filtro-pill--verde" data-filtro="OPTIMO">
                    <span class="status-dot status-dot--verde"></span>Nivel óptimo
                </button>
            </div>
        </div>
        <div class="inv-toolbar__acciones">
            <button type="button" id="btn-abrir-crear" class="btn btn--ghost btn--sm">+ Crear insumo</button>
        </div>
    </div>

    <section class="insumos-grid" id="insumos-grid">
        <c:forEach var="insumo" items="${insumos}">
            <c:set var="estado" value="${estados[insumo.idInsumo]}"/>
            <c:set var="claseColor" value="${estado == 'SIN_STOCK' ? 'rojo' : (estado == 'BAJO_MINIMO' ? 'amarillo' : 'verde')}"/>
            <article class="insumo-card insumo-card--${claseColor}" data-nombre="${fn:toLowerCase(insumo.nombre)}" data-estado="${estado}">
                <button type="button" class="insumo-card__editar" title="Editar insumo" aria-label="Editar insumo"
                        data-id="${insumo.idInsumo}" data-nombre="${insumo.nombre}" data-unidad="${insumo.unidadMedida}" data-minimo="${insumo.stockMinimo}">&#9998;</button>
                <button type="button" class="insumo-card__eliminar" title="Eliminar insumo" aria-label="Eliminar insumo"
                        data-id="${insumo.idInsumo}" data-nombre="${insumo.nombre}">&#128465;</button>
                <span class="insumo-card__estado status-dot status-dot--${claseColor}" title="Estado del stock"></span>
                <h3 class="insumo-card__nombre">${insumo.nombre}</h3>
                <div class="insumo-card__cantidad">
                    <span class="insumo-card__cantidad-valor"><fmt:formatNumber value="${insumo.stockActual}" minFractionDigits="2" maxFractionDigits="2"/></span>
                    <span class="insumo-card__unidad">${insumo.unidadMedida}</span>
                    <span class="insumo-card__stock-acciones">
                        <button type="button" class="insumo-card__stock-btn insumo-card__stock-btn--add"
                                data-id="${insumo.idInsumo}" data-nombre="${insumo.nombre}" data-unidad="${insumo.unidadMedida}" title="Añadir stock" aria-label="Añadir stock de ${insumo.nombre}">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 19V5M5 12l7-7 7 7"/></svg>
                        </button>
                        <button type="button" class="insumo-card__stock-btn insumo-card__stock-btn--reduce"
                                data-id="${insumo.idInsumo}" data-nombre="${insumo.nombre}" data-unidad="${insumo.unidadMedida}" data-stock="${insumo.stockActual}" title="Reducir stock" aria-label="Reducir stock de ${insumo.nombre}">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 5v14M19 12l-7 7-7-7"/></svg>
                        </button>
                    </span>
                </div>
                <div class="insumo-card__minimo">Mínimo: <fmt:formatNumber value="${insumo.stockMinimo}" minFractionDigits="2" maxFractionDigits="2"/> ${insumo.unidadMedida}</div>
            </article>
        </c:forEach>
        <p class="vacio vacio--filtro" id="sin-resultados" hidden>Ningún insumo coincide con el filtro.</p>
    </section>
    </section>
</main>

<div class="modal-overlay" id="modal-crear-insumo" role="dialog" aria-modal="true" aria-labelledby="modal-crear-titulo">
    <div class="modal">
        <h3 id="modal-crear-titulo">Crear insumo</h3>
        <p class="hint">Registra un insumo nuevo con su nivel mínimo (opcional).</p>
        <form action="${pageContext.request.contextPath}/insumos" method="post" class="form" id="form-crear-insumo" novalidate>
            <input type="hidden" name="accion" value="crear">
            <label>Nombre
                <input type="text" name="nombre" id="crear-nombre" maxlength="100" required placeholder="Ej: Cilantro fresco">
            </label>
            <label>Unidad
                <select name="unidadMedida" id="crear-unidad" required>
                    <option value="kg">kg</option>
                    <option value="l">l</option>
                    <option value="unidades">unidades</option>
                </select>
            </label>
            <label>Stock mínimo
                <input type="number" name="stockMinimo" id="crear-minimo" step="0.01" min="0" required>
            </label>
            <label>Stock inicial
                <input type="number" name="stockInicial" id="crear-inicial" step="0.01" min="0" required value="0">
            </label>
            <div class="modal__acciones">
                <button type="button" class="btn btn--ghost" id="modal-crear-cancelar">Cancelar</button>
                <button type="submit" class="btn btn--ok">Crear insumo</button>
            </div>
        </form>
    </div>
</div>

<div class="modal-overlay" id="modal-editar-insumo" role="dialog" aria-modal="true" aria-labelledby="modal-editar-titulo">
    <div class="modal">
        <h3 id="modal-editar-titulo">Editar insumo</h3>
        <p class="hint" id="editar-encabezado">Actualiza el insumo y guarda todos los cambios de una vez.</p>
        <form action="${pageContext.request.contextPath}/insumos" method="post" class="form" id="form-editar-insumo" novalidate>
            <input type="hidden" name="accion" value="editar">
            <input type="hidden" name="idInsumo" id="editar-id">
            <label>Nombre
                <input type="text" name="nombre" id="editar-nombre" maxlength="100" required>
            </label>
            <label>Unidad
                <select name="unidadMedida" id="editar-unidad" required>
                    <option value="kg">kg</option>
                    <option value="l">l</option>
                    <option value="unidades">unidades</option>
                </select>
            </label>
            <label>Stock mínimo
                <input type="number" name="stockMinimo" id="editar-minimo" step="0.01" min="0" required>
            </label>
            <div class="modal__acciones">
                <button type="button" class="btn btn--ghost" id="modal-editar-cancelar">Cancelar</button>
                <button type="submit" class="btn btn--ok">Guardar cambios</button>
            </div>
        </form>
    </div>
</div>

<form action="${pageContext.request.contextPath}/insumos" method="post" id="form-envio-eliminar" style="display:none;">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idInsumo" id="envio-eliminar-id">
    <input type="hidden" name="opcion" value="confirmar">
</form>

<div class="modal-overlay" id="modal-agregar-stock" role="dialog" aria-modal="true" aria-labelledby="modal-agregar-titulo">
    <div class="modal modal--stock-add">
        <h3 id="modal-agregar-titulo" class="modal__titulo-centrado modal__titulo--add">Añadir stock</h3>
        <form action="${pageContext.request.contextPath}/insumos" method="post" class="form form--confirmable"
              data-entero="false" data-titulo="Confirmar entrada" data-confirmar="Registrar">
            <input type="hidden" name="accion" value="movimiento">
            <input type="hidden" name="tipoMovimiento" value="entrada">
            <input type="hidden" name="idInsumo" id="agregar-insumo-id">
            <div class="modal__insumo-display">
                <span class="modal__insumo-label">Insumo</span>
                <span class="modal__insumo-nombre" id="agregar-insumo-nombre"></span>
            </div>
            <label>Cantidad <span class="unidad-hint"></span>
                <input type="number" name="cantidad" step="0.01" min="0.01" required autofocus>
            </label>
            <p class="form__error" aria-live="polite"></p>
            <div class="modal__acciones">
                <button type="button" class="btn btn--ghost" id="modal-agregar-cancelar">Cancelar</button>
                <button type="submit" class="btn btn--ok">Registrar</button>
            </div>
        </form>
    </div>
</div>

<div class="modal-overlay" id="modal-reducir-stock" role="dialog" aria-modal="true" aria-labelledby="modal-reducir-titulo">
    <div class="modal modal--stock-reduce">
        <h3 id="modal-reducir-titulo" class="modal__titulo-centrado modal__titulo--reduce">Reducir stock</h3>
        <form action="${pageContext.request.contextPath}/insumos" method="post" class="form form--confirmable"
              data-entero="false" data-titulo="Confirmar reduccion" data-confirmar="Confirmar reduccion">
            <input type="hidden" name="accion" value="movimiento">
            <input type="hidden" name="tipoMovimiento" value="reduccion">
            <input type="hidden" name="idInsumo" id="reducir-insumo-id">
            <div class="modal__insumo-display">
                <span class="modal__insumo-label">Insumo</span>
                <span class="modal__insumo-nombre" id="reducir-insumo-nombre"></span>
            </div>
            <label>Cantidad a reducir <span class="unidad-hint"></span>
                <input type="number" name="cantidad" step="0.01" min="0.01" required autofocus>
            </label>
            <p class="panel__hint stock-disponible-hint"></p>
            <p class="form__error" aria-live="polite"></p>
            <div class="modal__acciones">
                <button type="button" class="btn btn--ghost" id="modal-reducir-cancelar">Cancelar</button>
                <button type="submit" class="btn btn--warn">Reducir stock</button>
            </div>
        </form>
    </div>
</div>

<div class="modal-overlay" id="modal-confirm" role="dialog" aria-modal="true" aria-labelledby="modal-titulo">
    <div class="modal">
        <div class="modal__cabecera">
            <span class="modal__icono" id="modal-icono" aria-hidden="true">&#10003;</span>
            <h3 id="modal-titulo">Confirmar</h3>
        </div>
        <p class="hint" id="modal-intro">Por favor, verifica los datos antes de guardar:</p>
        <div class="modal__resumen-grid" id="modal-resumen-grid"></div>
        <p class="modal__resumen" id="modal-resumen"></p>
        <div class="modal__acciones">
            <button type="button" class="btn btn--ghost" id="modal-cancelar">Cancelar</button>
            <button type="button" class="btn btn--ok" id="modal-confirmar">Confirmar</button>
        </div>
    </div>
</div>

<c:if test="${modo == 'crear'}">
<script>window.__insumoAbrirCrear = true;</script>
</c:if>
<c:if test="${not empty insumo}">
<script>window.__insumoEditar = { id: ${insumo.idInsumo}, nombre: "${insumo.nombre}", unidad: "${insumo.unidadMedida}", minimo: ${insumo.stockMinimo} };</script>
</c:if>
<script src="${pageContext.request.contextPath}/js/toast.js"></script>
<script src="${pageContext.request.contextPath}/js/inventario.js"></script>
<script src="${pageContext.request.contextPath}/js/tema.js"></script>
</body>
</html>
