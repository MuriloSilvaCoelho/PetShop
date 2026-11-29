<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="${cliente.nome}" menu="clientes">
    <header class="pagina-topo">
        <div>
            <h1><c:out value="${cliente.nome}"/></h1>
            <p class="sub">Cliente desde ${pet:data(cliente.dataCadastro)}</p>
        </div>
        <div class="acoes">
            <a class="botao botao-primario" href="${ctx}/animais?acao=novo&amp;idCliente=${cliente.idCliente}">Cadastrar animal</a>
            <a class="botao" href="${ctx}/clientes?acao=editar&amp;id=${cliente.idCliente}">Editar</a>
            <t:acaoPost destino="clientes" acao="excluir" registro="${cliente.idCliente}" rotulo="Excluir" classe="botao-perigo"
                        confirmar="Excluir o cliente ${cliente.nome}? Esta ação não pode ser desfeita."/>
        </div>
    </header>

    <dl class="cartao detalhes">
        <div><dt>CPF</dt><dd class="num">${pet:cpf(cliente.cpf)}</dd></div>
        <div><dt>Data de nascimento</dt><dd>${pet:data(cliente.dataNascimento)}</dd></div>
        <div><dt>Telefone</dt><dd class="num"><c:out value="${pet:telefone(cliente.telefone)}" default="—"/></dd></div>
        <div><dt>E-mail</dt><dd><c:out value="${cliente.email}" default="—"/></dd></div>
        <div class="largo">
            <dt>Endereço</dt>
            <dd>
                <c:choose>
                    <c:when test="${empty cliente.endereco}">—</c:when>
                    <c:otherwise>
                        <c:out value="${cliente.endereco}"/><c:if test="${not empty cliente.numero}">, <c:out value="${cliente.numero}"/></c:if><c:if test="${not empty cliente.bairro}"> - <c:out value="${cliente.bairro}"/></c:if><c:if test="${not empty cliente.cidade}"> - <c:out value="${cliente.cidade}"/></c:if><c:if test="${not empty cliente.cep}"> - CEP ${pet:cep(cliente.cep)}</c:if>
                    </c:otherwise>
                </c:choose>
            </dd>
        </div>
    </dl>

    <div class="secao-titulo"><h2>Animais</h2></div>
    <c:choose>
        <c:when test="${empty cliente.animais}">
            <p class="vazio">Este cliente ainda não tem animais cadastrados.</p>
        </c:when>
        <c:otherwise>
            <div class="tabela-rolavel">
                <table>
                    <thead><tr><th>Nome</th><th>Espécie e raça</th><th>Porte</th><th>Idade</th></tr></thead>
                    <tbody>
                        <c:forEach items="${cliente.animais}" var="a">
                            <tr>
                                <td><a href="${ctx}/animais?acao=detalhe&amp;id=${a.idAnimal}"><c:out value="${a.nome}"/></a></td>
                                <td><c:out value="${a.especie}"/><c:if test="${not empty a.raca}">, <c:out value="${a.raca}"/></c:if></td>
                                <td>${a.porte.descricao}</td>
                                <td><c:out value="${pet:idade(a.dataNascimento)}" default="—"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</t:layout>
