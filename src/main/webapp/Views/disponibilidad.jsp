<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Disponibilidad del turno | Dark Kitchen</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/menu.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/dish-circle.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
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
            <a class="vista__pill is-on" href="${pageContext.request.contextPath}/tablero">Cocinero</a>
            <a class="vista__pill" href="${pageContext.request.contextPath}/insumos">Admin.&nbsp;bodega</a>
            <a class="vista__pill" href="${pageContext.request.contextPath}/marcas">Administrador</a>
        </div>
        <button type="button" id="toggle-tema" class="toggle" aria-pressed="false">&#9790;&nbsp;Modo oscuro</button>
    </div>
</header>
<nav class="tabsbar" aria-label="Secciones disponibles">
    <a class="tab" href="${pageContext.request.contextPath}/tablero">Tablero</a>
    <a class="tab is-on" href="${pageContext.request.contextPath}/disponibilidad">Disponibilidad</a>
</nav>

<main class="menu-wrap">
    <section class="panel">
        <div class="menu-toolbar">
            <div class="menu-toolbar__buscar">
                <div class="buscador">
                    <input type="text" id="buscador-disponibilidad" class="input-filtro"
                           placeholder="Buscar plato..." aria-label="Buscar plato por nombre">
                </div>
                <div class="selector-marca">
                    <select id="filtro-marca-disponibilidad" aria-label="Filtrar platos por restaurante">
                        <option value="todos" selected>Todos los restaurantes</option>
                        <c:forEach var="marca" items="${marcas}">
                            <option value="${marca.idMarca}">${marca.nombre}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="filtros-menu" id="filtros-menu" role="group" aria-label="Filtrar platos por estado">
                    <button type="button" class="filtro-pill is-on" data-filtro="todos">Todos</button>
                    <button type="button" class="filtro-pill filtro-pill--ok" data-filtro="DISPONIBLE">
                        <span class="status-dot status-dot--verde"></span>Disponibles
                    </button>
                    <button type="button" class="filtro-pill filtro-pill--error" data-filtro="BLOQUEADO">
                        <span class="status-dot status-dot--rojo"></span>Bloqueados
                    </button>
                </div>
            </div>
        </div>

        <c:if test="${not empty faltantes}">
            <div class="modal-overlay is-abierto" id="modal-faltantes" style="display:flex;position:fixed;inset:0;z-index:60;align-items:center;justify-content:center;background:rgba(2,6,12,.6);">
                <div class="modal" style="max-width:420px;width:100%;background:var(--surface);color:var(--text);border:1px solid var(--border);border-radius:14px;padding:1.4rem;">
                    <h3 style="margin:0 0 .8rem;">Insumos faltantes</h3>
                    <ul style="list-style:none;margin:0 0 1rem;padding:0;display:flex;flex-direction:column;gap:.5rem;">
                        <c:forEach var="f" items="${faltantes}">
                            <li style="display:flex;justify-content:space-between;background:var(--surface-2);border:1px solid var(--border);border-radius:8px;padding:.5rem .8rem;">
                                <span>${f.key.nombre}</span>
                                <span style="color:var(--error,#ef4444);font-weight:700;">Faltan <fmt:formatNumber value="${f.value}" minFractionDigits="2" maxFractionDigits="2"/> ${f.key.unidadMedida}</span>
                            </li>
                        </c:forEach>
                    </ul>
                    <a href="${pageContext.request.contextPath}/disponibilidad" class="btn btn--ghost" style="display:inline-block;text-decoration:none;">Cerrar</a>
                </div>
            </div>
        </c:if>
        <div class="menu-grid" id="menu-grid">
            <c:forEach var="plato" items="${platos}">
                <c:set var="marcaDelPlato" value="${null}"/>
                <c:forEach var="m" items="${marcas}"><c:if test="${m.idMarca == plato.idMarca}"><c:set var="marcaDelPlato" value="${m}"/></c:if></c:forEach>
                <c:set var="estadoPlato" value="${estados[plato.idPlato]}"/>
                <article class="dish-circle ${estadoPlato == 'BLOQUEADO' ? 'dish-circle--bloqueado' : ''}"
                         data-estado="${estadoPlato}" data-nombre="${fn:toLowerCase(plato.nombre)}" data-restaurante="${plato.idMarca}" style="--marca: ${marcaDelPlato.color};">
                    <p class="dish-circle__marca">${marcaDelPlato.nombre}</p>
                    <h3 class="dish-circle__nombre">${plato.nombre}</h3>
                    <c:choose>
                        <c:when test="${estadoPlato == 'DISPONIBLE'}">
                            <span class="estado estado--disponible">Disponible</span>
                        </c:when>
                        <c:otherwise>
                            <span class="estado estado--bloqueado">Bloqueado</span>
                            <a class="dish-circle__alerta" title="Ver insumos faltantes" aria-label="Ver insumos faltantes"
                               href="${pageContext.request.contextPath}/disponibilidad?accion=detalle&idPlato=${plato.idPlato}">&#9888;</a>
                        </c:otherwise>
                    </c:choose>
                </article>
            </c:forEach>
            <p class="menu-vacio menu-vacio--filtro" id="sin-resultados-menu" hidden>Ningun plato coincide con el filtro.</p>
        </div>
    </section>
</main>
<script src="${pageContext.request.contextPath}/js/menu-filtros.js"></script>
<script src="${pageContext.request.contextPath}/js/disponibilidad.js"></script>
<script src="${pageContext.request.contextPath}/js/tema.js"></script>
</body>
</html>
