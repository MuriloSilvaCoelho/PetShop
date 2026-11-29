<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="${animal.nome}" menu="animais">
    <header class="pagina-topo">
        <div>
            <h1><c:out value="${animal.nome}"/></h1>
            <p class="sub">${animal.sexo.descricao}, <c:out value="${animal.especie}"/><c:if test="${not empty animal.raca}">, <c:out value="${animal.raca}"/></c:if></p>
        </div>
        <div class="acoes">
            <a class="botao botao-primario" href="${ctx}/atendimentos?acao=novo&amp;idAnimal=${animal.idAnimal}">Agendar atendimento</a>
            <a class="botao" href="${ctx}/animais?acao=editar&amp;id=${animal.idAnimal}">Editar</a>
            <t:acaoPost destino="animais" acao="excluir" registro="${animal.idAnimal}" rotulo="Excluir" classe="botao-perigo"
                        confirmar="Excluir o animal ${animal.nome}? Esta ação não pode ser desfeita."/>
        </div>
    </header>

    <dl class="cartao detalhes">
        <div><dt>Tutor</dt><dd><a href="${ctx}/clientes?acao=detalhe&amp;id=${animal.cliente.idCliente}"><c:out value="${animal.cliente.nome}"/></a></dd></div>
        <div><dt>Porte</dt><dd>${animal.porte.descricao}</dd></div>
        <div><dt>Peso</dt><dd class="num">${pet:numero(animal.peso)} kg</dd></div>
        <div><dt>Nascimento</dt><dd><c:out value="${pet:data(animal.dataNascimento)}" default="—"/><c:if test="${not empty animal.dataNascimento}"> (${pet:idade(animal.dataNascimento)})</c:if></dd></div>
        <div><dt>Cor</dt><dd><c:out value="${animal.cor}" default="—"/></dd></div>
        <div><dt>Alergias</dt><dd><c:out value="${animal.alergias}" default="Nenhuma informada"/></dd></div>
        <div class="largo"><dt>Observações</dt><dd><c:out value="${animal.observacoes}" default="—"/></dd></div>
    </dl>

    <div class="secao-titulo"><h2>Histórico de atendimentos</h2></div>
    <c:choose>
        <c:when test="${empty atendimentos}">
            <p class="vazio">Nenhum atendimento registrado para este animal.</p>
        </c:when>
        <c:otherwise>
            <div class="tabela-rolavel">
                <table>
                    <thead><tr><th>Data</th><th>Horário</th><th>Total</th><th>Status</th><th>Pagamento</th></tr></thead>
                    <tbody>
                        <c:forEach items="${atendimentos}" var="a">
                            <tr>
                                <td><a href="${ctx}/atendimentos?acao=detalhe&amp;id=${a.idAtendimento}">${pet:data(a.dataAtendimento)}</a></td>
                                <td class="num">${pet:hora(a.horario)}</td>
                                <td class="num">${pet:moeda(a.valorTotal)}</td>
                                <td><span class="selo selo-${fn:toLowerCase(a.status)}">${a.status.descricao}</span></td>
                                <td><c:if test="${not empty a.pagamento}"><span class="selo selo-${fn:toLowerCase(a.pagamento.status)}">${a.pagamento.status.descricao}</span></c:if></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</t:layout>
