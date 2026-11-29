<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="Serviços" menu="servicos">
    <header class="pagina-topo">
        <div>
            <h1>Serviços</h1>
            <p class="sub">${fn:length(servicos)} cadastrados</p>
        </div>
        <a class="botao botao-primario" href="${ctx}/servicos?acao=novo">Novo serviço</a>
    </header>

    <c:choose>
        <c:when test="${empty servicos}">
            <p class="vazio">Nenhum serviço cadastrado ainda.
                <a href="${ctx}/servicos?acao=novo">Cadastre o primeiro</a> para poder agendar atendimentos.</p>
        </c:when>
        <c:otherwise>
            <div class="tabela-rolavel">
                <table>
                    <thead>
                        <tr><th>Serviço</th><th>Categoria</th><th>Duração</th><th class="direita">Valor</th><th>Situação</th><th><span class="sr-only">Ações</span></th></tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${servicos}" var="s">
                            <tr class="${s.ativo ? '' : 'linha-inativa'}">
                                <td>
                                    <strong><c:out value="${s.nome}"/></strong>
                                    <c:if test="${not empty s.descricao}"><br><span class="mudo"><c:out value="${s.descricao}"/></span></c:if>
                                </td>
                                <td><c:out value="${s.categoria}"/></td>
                                <td class="num">${s.duracaoMinutos} min</td>
                                <td class="num direita">${pet:moeda(s.valor)}</td>
                                <td><span class="selo ${s.ativo ? 'selo-ativo' : 'selo-inativo'}">${s.ativo ? 'Ativo' : 'Inativo'}</span></td>
                                <td class="acoes-celula">
                                    <a class="botao botao-pequeno" href="${ctx}/servicos?acao=editar&amp;id=${s.idServico}">Editar</a>
                                    <t:acaoPost destino="servicos" acao="alternar" registro="${s.idServico}" rotulo="${s.ativo ? 'Desativar' : 'Ativar'}"/>
                                    <t:acaoPost destino="servicos" acao="excluir" registro="${s.idServico}" rotulo="Excluir" classe="botao-perigo"
                                                confirmar="Excluir o serviço ${s.nome}? Esta ação não pode ser desfeita."/>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</t:layout>
