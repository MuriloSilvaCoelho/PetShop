<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="Animais" menu="animais">
    <header class="pagina-topo">
        <div>
            <h1>Animais</h1>
            <p class="sub">${fn:length(animais)} cadastrados</p>
        </div>
        <a class="botao botao-primario" href="${ctx}/animais?acao=novo">Novo animal</a>
    </header>

    <c:choose>
        <c:when test="${empty animais}">
            <p class="vazio">Nenhum animal cadastrado ainda.
                <a href="${ctx}/animais?acao=novo">Cadastre o primeiro</a>.</p>
        </c:when>
        <c:otherwise>
            <div class="busca">
                <label class="sr-only" for="busca">Buscar animal</label>
                <input id="busca" type="search" placeholder="Buscar por nome, espécie, raça ou tutor" data-filtro-tabela="tabela-animais">
            </div>
            <div class="tabela-rolavel">
                <table id="tabela-animais">
                    <thead>
                        <tr><th>Nome</th><th>Espécie e raça</th><th>Porte</th><th>Peso</th><th>Tutor</th><th><span class="sr-only">Ações</span></th></tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${animais}" var="a">
                            <tr>
                                <td><a href="${ctx}/animais?acao=detalhe&amp;id=${a.idAnimal}"><c:out value="${a.nome}"/></a></td>
                                <td><c:out value="${a.especie}"/><c:if test="${not empty a.raca}">, <c:out value="${a.raca}"/></c:if></td>
                                <td>${a.porte.descricao}</td>
                                <td class="num">${pet:numero(a.peso)} kg</td>
                                <td><a href="${ctx}/clientes?acao=detalhe&amp;id=${a.cliente.idCliente}"><c:out value="${a.cliente.nome}"/></a></td>
                                <td class="acoes-celula">
                                    <a class="botao botao-pequeno" href="${ctx}/animais?acao=editar&amp;id=${a.idAnimal}">Editar</a>
                                    <t:acaoPost destino="animais" acao="excluir" registro="${a.idAnimal}" rotulo="Excluir" classe="botao-perigo"
                                                confirmar="Excluir o animal ${a.nome}? Esta ação não pode ser desfeita."/>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <p class="vazio" data-sem-resultado hidden>Nenhum animal encontrado para essa busca.</p>
        </c:otherwise>
    </c:choose>
</t:layout>
