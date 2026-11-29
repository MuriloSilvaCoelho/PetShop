<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<c:set var="codigo" value="${requestScope['javax.servlet.error.status_code']}"/>
<t:layout titulo="Não foi possível concluir" menu="">
    <header class="pagina-topo">
        <c:choose>
            <c:when test="${codigo == 404}"><h1>Página não encontrada</h1></c:when>
            <c:when test="${codigo == 403}"><h1>Requisição bloqueada</h1></c:when>
            <c:when test="${codigo == 400 || codigo == 405}"><h1>Pedido inválido</h1></c:when>
            <c:otherwise><h1>Algo deu errado por aqui</h1></c:otherwise>
        </c:choose>
    </header>
    <div class="cartao">
        <c:choose>
            <c:when test="${codigo == 404}"><p>O endereço que você abriu não existe. Use o menu para voltar às telas do sistema.</p></c:when>
            <c:when test="${codigo == 403}"><p>A sessão expirou ou o formulário estava desatualizado. Volte, recarregue a página e envie de novo.</p></c:when>
            <c:when test="${codigo == 400 || codigo == 405}"><p>Não foi possível entender esse pedido. Volte e tente novamente pelos botões do sistema.</p></c:when>
            <c:otherwise><p>O erro foi registrado no servidor. Tente de novo em instantes; se continuar, avise o responsável pelo sistema.</p></c:otherwise>
        </c:choose>
        <a class="botao botao-primario" href="${ctx}/inicio">Voltar ao início</a>
    </div>
</t:layout>
