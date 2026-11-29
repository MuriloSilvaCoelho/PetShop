<%@ tag description="Botão que envia um POST protegido por token CSRF (excluir, ativar, mudar status...)" pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ attribute name="destino" required="true" description="Caminho do servlet, ex.: clientes" %>
<%@ attribute name="acao" required="true" %>
<%@ attribute name="rotulo" required="true" %>
<%@ attribute name="registro" required="false" description="Valor do campo id" %>
<%@ attribute name="campo" required="false" description="Nome de um campo extra" %>
<%@ attribute name="valor" required="false" description="Valor do campo extra" %>
<%@ attribute name="classe" required="false" %>
<%@ attribute name="confirmar" required="false" description="Texto de confirmação antes de enviar" %>
<form method="post" action="${ctx}/${fn:escapeXml(destino)}" class="inline"<c:if test="${not empty confirmar}"> data-confirmar="${fn:escapeXml(confirmar)}"</c:if>>
    <input type="hidden" name="_csrf" value="${csrf}">
    <input type="hidden" name="acao" value="${fn:escapeXml(acao)}">
    <c:if test="${not empty registro}"><input type="hidden" name="id" value="${fn:escapeXml(registro)}"></c:if>
    <c:if test="${not empty campo}"><input type="hidden" name="${fn:escapeXml(campo)}" value="${fn:escapeXml(valor)}"></c:if>
    <button type="submit" class="botao botao-pequeno ${fn:escapeXml(classe)}">${fn:escapeXml(rotulo)}</button>
</form>
