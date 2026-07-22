<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pase de cocina | Dark Kitchen</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/kanban.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <style>
        .modal-confirmar {
            position: fixed; inset: 0; z-index: 65; display: none;
            align-items: center; justify-content: center; padding: 1rem;
            background: rgba(2, 6, 12, .58);
        }
        .modal-confirmar.is-abierto { display: flex; }
        .modal-confirmar__panel {
            width: 100%; max-width: 400px; background: var(--surface);
            color: var(--text); border: 1px solid var(--border);
            border-radius: 16px; box-shadow: var(--shadow); padding: 1.6rem;
        }
        .modal-confirmar__cabecera { display: flex; align-items: center; gap: .65rem; margin-bottom: .7rem; }
        .modal-confirmar__icono {
            flex-shrink: 0; display: inline-flex; align-items: center; justify-content: center;
            width: 34px; height: 34px; border-radius: 50%;
            background: rgba(245, 165, 36, .14); color: #f5a524; font-size: 1.15rem;
        }
        .modal-confirmar__panel h2 { margin: 0; font-size: 1.1rem; }
        .modal-confirmar__texto { color: var(--muted); margin: 0 0 1.1rem; line-height: 1.5; font-size: .9rem; }
        .modal-confirmar__acciones { display: flex; justify-content: center; gap: 1.6rem; margin-top: 1.4rem; }
        .btn-descartar {
            cursor: pointer; background: transparent; border: 1px solid var(--border); color: var(--muted);
            border-radius: 999px; padding: .55rem 1.2rem; font-size: .85rem; font-weight: 600;
        }
        .btn-confirmar-retroceso {
            cursor: pointer; border: none; border-radius: 999px; padding: .55rem 1.2rem;
            font-size: .85rem; font-weight: 700; background: #f5a524; color: #2b1a02;
        }
        .pase-error { color: var(--error,#ef4444); font-weight: 600; margin: 0 0 .8rem; text-align: center; }
    </style>
</head>
<body data-rol="COCINERO">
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
    <a class="tab is-on" href="${pageContext.request.contextPath}/tablero">Tablero</a>
    <a class="tab" href="${pageContext.request.contextPath}/disponibilidad">Disponibilidad</a>
</nav>

<c:if test="${not empty error}">
    <p class="pase-error">${error}</p>
</c:if>

<main class="tablero">
    <c:set var="etapas" value="Recibido,En preparación,Listo,Entregado"/>
    <c:forEach var="etapa" items="${fn:split(etapas, ',')}" varStatus="etapaStatus">
        <c:set var="claveEtapa" value="${etapa == 'Recibido' ? 'RECIBIDO' : (etapa == 'En preparación' ? 'EN_PREPARACION' : (etapa == 'Listo' ? 'LISTO' : 'ENTREGADO'))}"/>
        <section class="col col--${claveEtapa}">
            <div class="col__head">
                <h2>${etapa}</h2>
                <div class="col__head-derecha">
                    <span class="col__count">
                        <c:set var="contador" value="0"/>
                        <c:forEach var="pedido" items="${pedidos}"><c:if test="${pedido.estado == etapa}"><c:set var="contador" value="${contador + 1}"/></c:if></c:forEach>
                        ${contador}
                    </span>
                </div>
            </div>
            <div class="col__cards">
                <c:set var="hayPedidos" value="false"/>
                <c:forEach var="pedido" items="${pedidos}">
                    <c:if test="${pedido.estado == etapa}">
                        <c:set var="hayPedidos" value="true"/>
                        <c:set var="platoPedido" value="${platosPorId[pedido.idPlato]}"/>
                        <c:set var="marcaPedido" value="${marcasPorId[platoPedido.idMarca]}"/>
                        <article class="ticket-card" data-marca="${marcaPedido.nombre}" style="--marca: ${marcaPedido.color};">
                            <div class="ticket-card__membrete" style="color:#04231a;"><p class="ticket-card__marca">${marcaPedido.nombre}</p></div>
                            <div class="ticket-card__body">
                                <c:if test="${etapa != 'Recibido'}">
                                    <form class="card__action ticket-card__nav ticket-card__nav--retro form-retroceder" method="get" action="${pageContext.request.contextPath}/tablero">
                                        <input type="hidden" name="accion" value="retroceder">
                                        <input type="hidden" name="idPedido" value="${pedido.idPedido}">
                                        <button type="submit" class="btn-icon btn-icon--retro" title="Retroceder etapa" aria-label="Retroceder etapa">
                                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 5l-7 7 7 7"/></svg>
                                        </button>
                                    </form>
                                </c:if>
                                <div class="ticket-card__content">
                                    <h3 class="ticket-card__plato">${platoPedido.nombre}</h3>
                                    <span class="ticket-card__id">#${pedido.idPedido}</span>
                                    <c:if test="${etapa == 'Entregado'}"><span class="card__done">Completado</span></c:if>
                                </div>
                                <c:if test="${etapa != 'Entregado'}">
                                    <form class="card__action ticket-card__nav ticket-card__nav--avanzar" method="post" action="${pageContext.request.contextPath}/tablero">
                                        <input type="hidden" name="accion" value="avanzar">
                                        <input type="hidden" name="idPedido" value="${pedido.idPedido}">
                                        <button type="submit" class="btn-icon btn-icon--avanzar" title="Avanzar etapa" aria-label="Avanzar etapa">
                                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 5l7 7-7 7"/></svg>
                                        </button>
                                    </form>
                                </c:if>
                            </div>
                        </article>
                    </c:if>
                </c:forEach>
                <c:if test="${!hayPedidos}">
                    <p class="col__empty">Sin pedidos en esta etapa.</p>
                </c:if>
            </div>
        </section>
    </c:forEach>
</main>

<c:if test="${not empty confirmarRetroceso}">
    <div class="modal-confirmar is-abierto" id="modal-confirmar-retroceso">
        <div class="modal-confirmar__panel">
            <div class="modal-confirmar__cabecera">
                <span class="modal-confirmar__icono" aria-hidden="true">&#8634;</span>
                <h2>&iquest;Retroceder pedido #${confirmarRetroceso}?</h2>
            </div>
            <p class="modal-confirmar__texto">Confirma que deseas devolver este pedido a la fase anterior. Si estaba en preparaci&oacute;n, el stock consumido se repone.</p>
            <div class="modal-confirmar__acciones">
                <form method="post" action="${pageContext.request.contextPath}/tablero">
                    <input type="hidden" name="accion" value="retroceder">
                    <input type="hidden" name="idPedido" value="${confirmarRetroceso}">
                    <input type="hidden" name="opcion" value="cancelar">
                    <button type="submit" class="btn-descartar">Cancelar</button>
                </form>
                <form method="post" action="${pageContext.request.contextPath}/tablero">
                    <input type="hidden" name="accion" value="retroceder">
                    <input type="hidden" name="idPedido" value="${confirmarRetroceso}">
                    <input type="hidden" name="opcion" value="confirmar">
                    <button type="submit" class="btn-confirmar-retroceso">S&iacute;, retroceder</button>
                </form>
            </div>
        </div>
    </div>
</c:if>

<script src="${pageContext.request.contextPath}/js/kanban.js"></script>
<script src="${pageContext.request.contextPath}/js/tema.js"></script>
</body>
</html>
