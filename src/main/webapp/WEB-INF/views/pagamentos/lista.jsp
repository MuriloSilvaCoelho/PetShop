<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="Pagamentos" menu="pagamentos">
    <header class="pagina-topo">
        <div>
            <h1>Pagamentos</h1>
            <p class="sub">Os pendentes aparecem primeiro. Cada pagamento é criado junto com o atendimento.</p>
        </div>
    </header>

    <c:choose>
        <c:when test="${empty pagamentos}">
            <p class="vazio">Nenhum pagamento ainda. Eles surgem automaticamente quando você
                <a href="${ctx}/atendimentos?acao=novo">agenda um atendimento</a>.</p>
        </c:when>
        <c:otherwise>
            <div class="tabela-rolavel">
                <table>
                    <thead>
                        <tr><th>Atendimento</th><th>Animal</th><th class="direita">Valor</th><th>Forma</th><th>Status</th><th>Pago em</th><th><span class="sr-only">Ações</span></th></tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${pagamentos}" var="p">
                            <tr>
                                <td class="num">${pet:data(p.atendimento.dataAtendimento)} às ${pet:hora(p.atendimento.horario)}</td>
                                <td>
                                    <c:out value="${p.atendimento.animal.nome}"/>
                                    <br><span class="mudo"><c:out value="${p.atendimento.animal.cliente.nome}"/></span>
                                </td>
                                <td class="num direita">${pet:moeda(p.valor)}</td>
                                <td>${p.formaPagamento.descricao}</td>
                                <td><span class="selo selo-${fn:toLowerCase(p.status)}">${p.status.descricao}</span></td>
                                <td class="num"><c:out value="${pet:data(p.dataPagamento)}" default="—"/></td>
                                <td class="acoes-celula"><a class="botao botao-pequeno" href="${ctx}/pagamentos?acao=detalhe&amp;id=${p.idPagamento}">Abrir</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</t:layout>
