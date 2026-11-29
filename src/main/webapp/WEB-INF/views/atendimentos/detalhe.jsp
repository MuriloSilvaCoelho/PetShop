<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="Atendimento de ${atendimento.animal.nome}" menu="atendimentos">
    <header class="pagina-topo">
        <div>
            <h1><c:out value="${atendimento.animal.nome}"/> <span class="selo selo-${fn:toLowerCase(atendimento.status)}">${atendimento.status.descricao}</span></h1>
            <p class="sub">${pet:data(atendimento.dataAtendimento)} às ${pet:hora(atendimento.horario)}, tutor
                <a href="${ctx}/clientes?acao=detalhe&amp;id=${atendimento.animal.cliente.idCliente}"><c:out value="${atendimento.animal.cliente.nome}"/></a></p>
        </div>
        <div class="acoes">
            <c:forEach items="${atendimento.proximosStatus}" var="proximo">
                <t:acaoPost destino="atendimentos" acao="status" registro="${atendimento.idAtendimento}"
                            campo="novoStatus" valor="${proximo}" rotulo="${proximo.rotuloAcao}"
                            classe="${proximo.name() == 'CANCELADO' ? 'botao-perigo' : 'botao-primario'}"
                            confirmar="${proximo.name() == 'CANCELADO' ? 'Cancelar este atendimento? O pagamento pendente também será cancelado.' : ''}"/>
            </c:forEach>
            <c:if test="${atendimento.podeEditar()}">
                <a class="botao botao-pequeno" href="${ctx}/atendimentos?acao=editar&amp;id=${atendimento.idAtendimento}">Editar</a>
            </c:if>
            <c:if test="${atendimento.podeExcluir()}">
                <t:acaoPost destino="atendimentos" acao="excluir" registro="${atendimento.idAtendimento}" rotulo="Excluir" classe="botao-perigo"
                            confirmar="Excluir este atendimento? Os serviços e o pagamento ligados a ele também serão removidos."/>
            </c:if>
        </div>
    </header>

    <div class="secao-titulo"><h2>Serviços</h2><span class="mudo">Duração prevista: ${atendimento.duracaoTotalMinutos} min</span></div>
    <div class="tabela-rolavel">
        <table>
            <thead><tr><th>Serviço</th><th>Categoria</th><th>Duração</th><th class="direita">Valor cobrado</th></tr></thead>
            <tbody>
                <c:forEach items="${atendimento.itens}" var="item">
                    <tr>
                        <td><c:out value="${item.servico.nome}"/></td>
                        <td><c:out value="${item.servico.categoria}"/></td>
                        <td class="num">${item.servico.duracaoMinutos} min</td>
                        <td class="num direita">${pet:moeda(item.valorUnitario)}</td>
                    </tr>
                </c:forEach>
            </tbody>
            <tfoot><tr><td colspan="3">Total</td><td class="num direita">${pet:moeda(atendimento.valorTotal)}</td></tr></tfoot>
        </table>
    </div>

    <dl class="cartao detalhes">
        <c:if test="${not empty atendimento.pagamento}">
            <div>
                <dt>Pagamento</dt>
                <dd><span class="selo selo-${fn:toLowerCase(atendimento.pagamento.status)}">${atendimento.pagamento.status.descricao}</span>
                    <a href="${ctx}/pagamentos?acao=detalhe&amp;id=${atendimento.pagamento.idPagamento}">Abrir cobrança</a></dd>
            </div>
            <div><dt>Forma</dt><dd>${atendimento.pagamento.formaPagamento.descricao}</dd></div>
        </c:if>
        <div class="largo"><dt>Observações</dt><dd><c:out value="${atendimento.observacoes}" default="—"/></dd></div>
    </dl>
</t:layout>
