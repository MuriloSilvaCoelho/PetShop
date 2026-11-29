<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="Pagamento" menu="pagamentos">
    <header class="pagina-topo">
        <div>
            <h1>${pet:moeda(pagamento.valor)} <span class="selo selo-${fn:toLowerCase(pagamento.status)}">${pagamento.status.descricao}</span></h1>
            <p class="sub">Atendimento de <c:out value="${pagamento.atendimento.animal.nome}"/> em
                ${pet:data(pagamento.atendimento.dataAtendimento)} às ${pet:hora(pagamento.atendimento.horario)}</p>
        </div>
        <div class="acoes">
            <c:if test="${pagamento.pendente}">
                <t:acaoPost destino="pagamentos" acao="confirmar" registro="${pagamento.idPagamento}" rotulo="Confirmar pagamento" classe="botao-primario"
                            confirmar="Confirmar o recebimento de ${pet:moeda(pagamento.valor)}?"/>
                <t:acaoPost destino="pagamentos" acao="cancelar" registro="${pagamento.idPagamento}" rotulo="Cancelar pagamento" classe="botao-perigo"
                            confirmar="Cancelar este pagamento?"/>
            </c:if>
            <a class="botao botao-pequeno" href="${ctx}/atendimentos?acao=detalhe&amp;id=${pagamento.atendimento.idAtendimento}">Ver atendimento</a>
        </div>
    </header>

    <dl class="cartao detalhes">
        <div><dt>Tutor</dt><dd><a href="${ctx}/clientes?acao=detalhe&amp;id=${pagamento.atendimento.animal.cliente.idCliente}"><c:out value="${pagamento.atendimento.animal.cliente.nome}"/></a></dd></div>
        <div><dt>Forma de pagamento</dt><dd>${pagamento.formaPagamento.descricao}</dd></div>
        <div><dt>Pago em</dt><dd><c:out value="${pet:data(pagamento.dataPagamento)}" default="Ainda não pago"/></dd></div>
    </dl>

    <c:if test="${pagamento.pendente}">
        <form method="post" action="${ctx}/pagamentos" class="acoes">
            <input type="hidden" name="_csrf" value="${csrf}">
            <input type="hidden" name="acao" value="forma">
            <input type="hidden" name="id" value="${pagamento.idPagamento}">
            <label for="formaPagamento">Trocar forma de pagamento</label>
            <select id="formaPagamento" name="formaPagamento" required>
                <c:forEach items="${formas}" var="f">
                    <option value="${f}" ${pagamento.formaPagamento == f ? 'selected' : ''}>${f.descricao}</option>
                </c:forEach>
            </select>
            <button type="submit" class="botao botao-pequeno">Alterar forma</button>
        </form>
    </c:if>
</t:layout>
