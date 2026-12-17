<%@ page pageEncoding="UTF-8" contentType="text/html; charset=UTF-8" %>
    <%@ include file="header.jspf" %>
        <h1>Mis pedidos</h1>
        <c:if test="${not empty param.ok}">
            <p class="okbox"> Pedido #<c:out value="${param.ok}" /> confirmado. ¡Gracias por tu compra!</p>
        </c:if>
        <c:if test="${not empty param.cancelado}">
            <p class="okbox">Pedido #<c:out value="${param.cancelado}" /> cancelado. Las unidades volvieron a la sucursal.</p>
        </c:if>
        <c:if test="${param.error == 'cancelar'}">
            <p class="alert">Este pedido ya no se puede cancelar: solo se cancelan pedidos pendientes.</p>
        </c:if>
        <c:if test="${empty pedidos}">
            <p>Aún no tienes pedidos.</p>
        </c:if>
        <c:if test="${not empty pedidos}">
            <table>
                <tr>
                    <th>#</th>
                    <th>Fecha</th>
                    <th>Sucursal</th>
                    <th>Entrega</th>
                    <th>Estado</th>
                    <th>Total</th>
                    <th></th>
                </tr>
                <c:forEach var="p" items="${pedidos}">
                    <tr>
                        <td>${p.id}</td>
                        <td>${p.fecha.toString().substring(0,16).replace('T',' ')}</td>
                        <td>${p.sucursal}</td>
                        <td>${p.tipo_entrega}</td>
                        <td>${p.estado}</td>
                        <td>
                            <fmt:formatNumber value="${p.total}" type="currency" currencySymbol="$"
                                maxFractionDigits="0" />
                        </td>
                        <td>
                            <c:if test="${p.estado == 'PENDIENTE'}">
                                <form method="post" action="${ctx}/pedido"
                                    onsubmit="return confirm('¿Cancelar el pedido #${p.id}? Las unidades volverán a la sucursal.');">
                                    <input type="hidden" name="accion" value="cancelar">
                                    <input type="hidden" name="id" value="${p.id}">
                                    <button class="link">Cancelar</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:if>
        <%@ include file="footer.jspf" %>
