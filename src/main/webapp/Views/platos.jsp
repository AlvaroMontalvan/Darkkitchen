<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Platos | Dark Kitchen</title>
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
    <a class="tab" href="${pageContext.request.contextPath}/marcas">Restaurantes</a>
    <a class="tab is-on" href="${pageContext.request.contextPath}/platos">Platos</a>
</nav>

<main class="gestion-main">
    <section class="panel">
        <div class="gestion-toolbar">
            <div class="gestion-toolbar__buscar">
                <div class="buscador buscador--platos">
                    <input type="text" id="buscador-platos" class="input-filtro"
                           placeholder="Buscar platillo o ingrediente..." aria-label="Buscar platillo o ingrediente">
                </div>
                <select id="filtro-restaurante" aria-label="Filtrar por restaurante">
                    <option value="">Todos los restaurantes</option>
                    <c:forEach var="marca" items="${marcas}">
                        <option value="${marca.idMarca}">${marca.nombre}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="gestion-toolbar__acciones">
                <button type="button" id="btn-abrir-nuevo" class="btn-link destacado">+ Nuevo plato</button>
            </div>
        </div>
        <div class="plato-lista" id="lista-platos">
            <c:forEach var="plato" items="${platos}">
                <c:set var="marcaDelPlato" value="${null}"/>
                <c:forEach var="m" items="${marcas}"><c:if test="${m.idMarca == plato.idMarca}"><c:set var="marcaDelPlato" value="${m}"/></c:if></c:forEach>
                <c:set var="busqueda" value="${fn:toLowerCase(plato.nombre)}"/>
                <c:forEach var="det" items="${plato.receta}">
                    <c:forEach var="ins" items="${insumos}"><c:if test="${ins.idInsumo == det.idInsumo}"><c:set var="busqueda" value="${busqueda} ${fn:toLowerCase(ins.nombre)}"/></c:if></c:forEach>
                </c:forEach>
                <article class="plato-card" data-id="${plato.idPlato}" data-restaurante-id="${plato.idMarca}" data-nombre="${fn:toLowerCase(plato.nombre)}"
                         data-busqueda="${busqueda}" style="--marca: ${marcaDelPlato.color};">
                    <div class="plato-card__fila-superior">
                        <div class="plato-card__titulos">
                            <h3 class="plato-card__nombre" title="${plato.nombre}">${plato.nombre}</h3>
                            <p class="plato-card__restaurante"><span class="plato-card__dot" aria-hidden="true"></span>${marcaDelPlato.nombre}</p>
                        </div>
                        <button type="button" class="plato-card__menu-btn" title="Más acciones" aria-label="Más acciones para ${plato.nombre}"
                                aria-haspopup="true" aria-expanded="false"
                                data-id="${plato.idPlato}" data-nombre="${plato.nombre}" data-restaurante-id="${plato.idMarca}"
                                data-ingredientes='[<c:forEach var="det" items="${plato.receta}" varStatus="st"><c:set var="unidadIng" value=""/><c:forEach var="ins" items="${insumos}"><c:if test="${ins.idInsumo == det.idInsumo}"><c:set var="unidadIng" value="${ins.unidadMedida}"/></c:if></c:forEach>{"insumoId":${det.idInsumo},"cantidad":${det.cantidad},"unidad":"${unidadIng}"}<c:if test="${!st.last}">,</c:if></c:forEach>]'>&#8942;</button>
                    </div>
                    <ul class="plato-card__ingredientes">
                        <c:forEach var="det" items="${plato.receta}" end="2">
                            <c:set var="unidadIng" value=""/>
                            <c:forEach var="ins" items="${insumos}"><c:if test="${ins.idInsumo == det.idInsumo}"><c:set var="unidadIng" value="${ins.unidadMedida}"/></c:if></c:forEach>
                            <li class="plato-card__fila-ingrediente">
                                <span class="plato-card__ing-nombre">
                                    <c:forEach var="ins" items="${insumos}"><c:if test="${ins.idInsumo == det.idInsumo}">${ins.nombre}</c:if></c:forEach>
                                </span>
                                <span class="plato-card__ing-cantidad">${det.cantidad} ${unidadIng}</span>
                            </li>
                        </c:forEach>
                    </ul>
                </article>
            </c:forEach>
            <p class="vacio" id="sin-resultados-platos" hidden>Ningun plato coincide con el filtro.</p>
        </div>
    </section>
</main>

<div class="modal-overlay" id="modal-plato" role="dialog" aria-modal="true" aria-labelledby="modal-plato-titulo">
    <div class="modal modal--plato">
        <h3 id="modal-plato-titulo">Nuevo plato</h3>
        <p class="hint">Nombre 2-100 caracteres. Agrega al menos un insumo con cantidad mayor a cero.</p>
        <form action="${pageContext.request.contextPath}/platos" method="post" class="form" id="form-plato" novalidate>
            <input type="hidden" name="accion" id="plato-accion" value="crear">
            <input type="hidden" name="idPlato" id="plato-id" value="">
            <div class="modal__scroll">
                <label>Nombre
                    <input type="text" name="nombre" id="plato-nombre" maxlength="100" required placeholder="Ej: Ensalada Cesar">
                </label>
                <label>Restaurante
                    <select name="idMarca" id="plato-restaurante" required>
                        <option value="">-- Selecciona un restaurante --</option>
                        <c:forEach var="marca" items="${marcas}">
                            <option value="${marca.idMarca}">${marca.nombre}</option>
                        </c:forEach>
                    </select>
                </label>
                <div>
                    <label style="margin-bottom:.5rem;">Receta (insumos)</label>
                    <div class="receta" id="receta-filas"></div>
                    <div class="receta__fila" id="receta-plantilla" style="display:none;">
                        <label>Insumo
                            <select name="idsInsumos" required disabled>
                                <option value="">-- Insumo --</option>
                                <c:forEach var="ins" items="${insumos}">
                                    <option value="${ins.idInsumo}" data-unidad="${ins.unidadMedida}">${ins.nombre}</option>
                                </c:forEach>
                            </select>
                        </label>
                        <label>Cantidad <span class="unidad-hint" style="font-weight:400;color:var(--muted);"></span>
                            <input type="number" name="cantidades" step="0.01" min="0.01" required disabled>
                        </label>
                        <button type="button" class="receta__quitar" title="Quitar insumo">&times;</button>
                    </div>
                    <button type="button" id="receta-agregar" class="receta__agregar">+ Agregar insumo</button>
                    <p class="form__error" aria-live="polite"></p>
                </div>
            </div>
            <div class="modal__acciones">
                <button type="button" class="btn btn--ghost" id="modal-plato-cancelar">Cancelar</button>
                <button type="submit" class="btn btn--ok" id="plato-guardar-btn">Guardar</button>
            </div>
        </form>
    </div>
</div>

<form action="${pageContext.request.contextPath}/platos" method="post" id="form-eliminar-plato" style="display:none;">
    <input type="hidden" name="accion" value="eliminar">
    <input type="hidden" name="idPlato" id="eliminar-plato-id">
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

<c:choose>
    <%-- confirmarCrearPlato/confirmarEditarPlato fallaron: como es un forward (no un
         redirect), el request todavia trae los parametros originales del POST. Los
         leemos con param/paramValues para reabrir el modal con lo que la persona
         escribio, en vez de en blanco -- distinguimos crear de editar por si vino
         o no el idPlato oculto del formulario. --%>
    <c:when test="${not empty error && empty param.idPlato}">
        <script>
        window.__platoError = "${fn:escapeXml(error)}";
        window.__platoReabrirCrear = {
            nombre: "${fn:escapeXml(param.nombre)}",
            idMarca: "${param.idMarca}",
            receta: [<c:forEach var="idIns" items="${paramValues.idsInsumos}" varStatus="st">{"insumoId":${empty idIns ? 'null' : idIns},"cantidad":${empty paramValues.cantidades[st.index] ? 'null' : paramValues.cantidades[st.index]}}<c:if test="${!st.last}">,</c:if></c:forEach>]
        };
        </script>
    </c:when>
    <c:when test="${not empty error && not empty param.idPlato}">
        <script>
        window.__platoError = "${fn:escapeXml(error)}";
        window.__platoReabrirEditar = {
            id: ${param.idPlato},
            nombre: "${fn:escapeXml(param.nombre)}",
            idMarca: "${param.idMarca}",
            receta: [<c:forEach var="idIns" items="${paramValues.idsInsumos}" varStatus="st">{"insumoId":${empty idIns ? 'null' : idIns},"cantidad":${empty paramValues.cantidades[st.index] ? 'null' : paramValues.cantidades[st.index]}}<c:if test="${!st.last}">,</c:if></c:forEach>]
        };
        </script>
    </c:when>
    <c:when test="${modo == 'crear'}">
        <script>window.__platoAbrirCrear = true;</script>
    </c:when>
    <c:when test="${not empty plato}">
        <script>
        window.__platoEditar = {
            id: ${plato.idPlato}, nombre: "${plato.nombre}", idMarca: ${plato.idMarca},
            receta: [<c:forEach var="det" items="${plato.receta}" varStatus="st"><c:set var="unidadIng" value=""/><c:forEach var="ins" items="${insumos}"><c:if test="${ins.idInsumo == det.idInsumo}"><c:set var="unidadIng" value="${ins.unidadMedida}"/></c:if></c:forEach>{"insumoId":${det.idInsumo},"cantidad":${det.cantidad},"unidad":"${unidadIng}"}<c:if test="${!st.last}">,</c:if></c:forEach>]
        };
        </script>
    </c:when>
</c:choose>
<script src="${pageContext.request.contextPath}/js/toast.js"></script>
<script src="${pageContext.request.contextPath}/js/platos.js"></script>
<script src="${pageContext.request.contextPath}/js/tema.js"></script>
</body>
</html>
