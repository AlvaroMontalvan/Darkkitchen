<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Restaurantes | Dark Kitchen</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/gestion.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/toast.css">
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
            <a class="vista__pill" href="${pageContext.request.contextPath}/insumos">Admin.&nbsp;bodega</a>
            <a class="vista__pill is-on" href="${pageContext.request.contextPath}/marcas">Administrador</a>
        </div>
        <button type="button" id="toggle-tema" class="toggle" aria-pressed="false">&#9790;&nbsp;Modo oscuro</button>
    </div>
</header>
<nav class="tabsbar" aria-label="Secciones disponibles">
    <a class="tab is-on" href="${pageContext.request.contextPath}/marcas">Restaurantes</a>
    <a class="tab" href="${pageContext.request.contextPath}/platos">Platos</a>
</nav>

<main class="gestion-main">
    <section class="panel">
        <c:if test="${not empty error}">
            <p style="color:var(--error,#ef4444);font-weight:600;margin:0 0 .8rem;">${error}</p>
        </c:if>
        <div class="gestion-toolbar">
            <div class="gestion-toolbar__buscar">
                <div class="buscador">
                    <input type="text" id="buscador-restaurantes" class="input-filtro"
                           placeholder="Buscar marca..." aria-label="Buscar restaurante por nombre">
                </div>
            </div>
            <div class="gestion-toolbar__acciones">
                <button type="button" id="btn-abrir-nuevo" class="btn-link destacado">+ Nuevo restaurante</button>
            </div>
        </div>
        <div class="marca-lista" id="lista-restaurantes">
            <c:forEach var="marca" items="${marcas}">
                <article class="marca-card" data-nombre="${fn:toLowerCase(marca.nombre)}" style="--marca: ${marca.color};">
                    <div class="marca-card__avatar">${fn:substring(marca.nombre,0,1)}</div>
                    <div class="marca-card__info">
                        <h3 class="marca-card__nombre">${marca.nombre}</h3>
                        <p class="marca-card__descripcion">${not empty marca.descripcion ? marca.descripcion : "Sin descripción"}</p>
                    </div>
                    <div class="marca-card__acciones">
                        <button type="button" class="tabla__accion-icono marca-editar" title="Editar restaurante" aria-label="Editar restaurante"
                                data-id="${marca.idMarca}" data-nombre="${marca.nombre}" data-descripcion="${marca.descripcion}" data-color="${marca.color}">&#9998;</button>
                        <button type="button" class="tabla__accion-icono tabla__accion-icono--eliminar marca-eliminar" title="Eliminar restaurante" aria-label="Eliminar restaurante"
                                data-id="${marca.idMarca}" data-nombre="${marca.nombre}">&#128465;</button>
                    </div>
                </article>
            </c:forEach>
            <p class="vacio vacio--filtro" id="sin-resultados-restaurantes" hidden>Ninguna marca coincide con la busqueda.</p>
        </div>
    </section>
</main>

<div class="modal-overlay" id="modal-restaurante" role="dialog" aria-modal="true" aria-labelledby="modal-restaurante-titulo">
    <div class="modal">
        <h3 id="modal-restaurante-titulo">Nuevo restaurante</h3>
        <p class="hint">Nombre 2-100 caracteres. Descripci&oacute;n opcional, m&aacute;ximo 255 caracteres.</p>
        <form action="${pageContext.request.contextPath}/marcas" method="post" class="form" id="form-restaurante" novalidate>
            <input type="hidden" name="accion" id="restaurante-accion" value="crear">
            <input type="hidden" name="idMarca" id="restaurante-id" value="">
            <label>Nombre
                <input type="text" name="nombre" id="restaurante-nombre" maxlength="100" required placeholder="Ej: Green Bowl">
            </label>
            <label>Descripci&oacute;n (opcional)
                <textarea name="descripcion" id="restaurante-descripcion" maxlength="255" rows="3" placeholder="Ej: Bowls saludables y veganos."></textarea>
            </label>
            <label>Color de marca
                <div class="campo-color">
                    <input type="color" name="color" id="restaurante-color" value="#f97316" aria-label="Selector de color de marca">
                    <input type="text" id="restaurante-color-hex" class="campo-color__hex" maxlength="7"
                           placeholder="#F97316" aria-label="C&oacute;digo hexadecimal del color de marca">
                </div>
            </label>
            <div class="modal__acciones">
                <button type="button" class="btn btn--ghost" id="modal-restaurante-cancelar">Cancelar</button>
                <button type="submit" class="btn btn--ok" id="restaurante-guardar-btn">Guardar</button>
            </div>
        </form>
    </div>
</div>

<form action="${pageContext.request.contextPath}/marcas" method="post" id="form-eliminar-restaurante" style="display:none;">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idMarca" id="eliminar-restaurante-id">
    <input type="hidden" name="opcion" value="confirmar">
</form>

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

<c:if test="${not empty modo && modo == 'editar' && not empty marca}">
<script>window.__marcaEditar = { id: ${marca.idMarca}, nombre: "${marca.nombre}", descripcion: "${marca.descripcion}", color: "${marca.color}" };</script>
</c:if>
<script src="${pageContext.request.contextPath}/js/toast.js"></script>
<script src="${pageContext.request.contextPath}/js/restaurantes.js"></script>
<script src="${pageContext.request.contextPath}/js/tema.js"></script>
</body>
</html>
