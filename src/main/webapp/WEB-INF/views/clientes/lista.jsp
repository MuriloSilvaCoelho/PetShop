<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="Clientes" menu="clientes">
    <header class="pagina-topo">
        <div>
            <h1>Clientes</h1>
            <p class="sub">${fn:length(clientes)} cadastrados</p>
        </div>
        <a class="botao botao-primario" href="${ctx}/clientes?acao=novo">Novo cliente</a>
    </header>

    <c:choose>
        <c:when test="${empty clientes}">
            <p class="vazio">Nenhum cliente cadastrado ainda.
                <a href="${ctx}/clientes?acao=novo">Cadastre o primeiro</a> para poder agendar atendimentos.</p>
        </c:when>
        <c:otherwise>
            <div class="busca">
                <label class="sr-only" for="busca">Buscar cliente</label>
                <input id="busca" type="search" placeholder="Buscar por nome, CPF ou telefone" data-filtro-tabela="tabela-clientes">
            </div>
            <div class="tabela-rolavel">
                <table id="tabela-clientes">
                    <thead>
                        <tr><th>Nome</th><th>CPF</th><th>Telefone</th><th>Cidade</th><th><span class="sr-only">Ações</span></th></tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${clientes}" var="c">
                            <tr>
                                <td><a href="${ctx}/clientes?acao=detalhe&amp;id=${c.idCliente}"><c:out value="${c.nome}"/></a></td>
                                <td class="num">${pet:cpf(c.cpf)}</td>
                                <td class="num"><c:out value="${pet:telefone(c.telefone)}" default="—"/></td>
                                <td><c:out value="${c.cidade}" default="—"/></td>
                                <td class="acoes-celula">
                                    <a class="botao botao-pequeno" href="${ctx}/clientes?acao=editar&amp;id=${c.idCliente}">Editar</a>
                                    <t:acaoPost destino="clientes" acao="excluir" registro="${c.idCliente}" rotulo="Excluir" classe="botao-perigo"
                                                confirmar="Excluir o cliente ${c.nome}? Esta ação não pode ser desfeita."/>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <p class="vazio" data-sem-resultado hidden>Nenhum cliente encontrado para essa busca.</p>
        </c:otherwise>
    </c:choose>
</t:layout>
