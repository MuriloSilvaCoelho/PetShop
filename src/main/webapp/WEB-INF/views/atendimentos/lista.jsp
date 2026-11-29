<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="Atendimentos" menu="atendimentos">
    <header class="pagina-topo">
        <div>
            <h1>Atendimentos</h1>
            <p class="sub">${fn:length(atendimentos)} ${empty filtro ? 'no total' : 'com este status'}</p>
        </div>
        <a class="botao botao-primario" href="${ctx}/atendimentos?acao=novo">Agendar atendimento</a>
    </header>

    <nav class="filtros" aria-label="Filtrar por status">
        <a href="${ctx}/atendimentos" aria-current="${empty filtro ? 'true' : 'false'}">Todos</a>
        <c:forEach items="${statusLista}" var="s">
            <a href="${ctx}/atendimentos?status=${s}" aria-current="${filtro == s ? 'true' : 'false'}">${s.descricao}</a>
        </c:forEach>
    </nav>

    <c:choose>
        <c:when test="${empty atendimentos}">
            <p class="vazio">Nenhum atendimento encontrado.
                <a href="${ctx}/atendimentos?acao=novo">Agende um atendimento</a>.</p>
        </c:when>
        <c:otherwise>
            <div class="tabela-rolavel">
                <table>
                    <thead>
                        <tr><th>Data e hora</th><th>Animal</th><th class="direita">Total</th><th>Status</th><th>Pagamento</th><th><span class="sr-only">Ações</span></th></tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${atendimentos}" var="a">
                            <tr>
                                <td class="num">${pet:data(a.dataAtendimento)} às ${pet:hora(a.horario)}</td>
                                <td>
                                    <a href="${ctx}/animais?acao=detalhe&amp;id=${a.animal.idAnimal}"><c:out value="${a.animal.nome}"/></a>
                                    <br><span class="mudo"><c:out value="${a.animal.cliente.nome}"/></span>
                                </td>
                                <td class="num direita">${pet:moeda(a.valorTotal)}</td>
                                <td><span class="selo selo-${fn:toLowerCase(a.status)}">${a.status.descricao}</span></td>
                                <td><c:if test="${not empty a.pagamento}"><span class="selo selo-${fn:toLowerCase(a.pagamento.status)}">${a.pagamento.status.descricao}</span></c:if></td>
                                <td class="acoes-celula"><a class="botao botao-pequeno" href="${ctx}/atendimentos?acao=detalhe&amp;id=${a.idAtendimento}">Abrir</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</t:layout>
