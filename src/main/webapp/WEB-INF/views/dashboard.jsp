<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="Início" menu="inicio">
    <header class="pagina-topo">
        <div>
            <h1>Agenda de hoje</h1>
            <p class="sub data-extenso">${pet:dataExtenso(hoje)}</p>
        </div>
        <a class="botao botao-primario" href="${ctx}/atendimentos?acao=novo">Agendar atendimento</a>
    </header>

    <dl class="resumo">
        <div><dt>Atendimentos hoje</dt><dd>${resumo.atendimentosHoje}</dd></div>
        <div><dt>Agendados pela frente</dt><dd>${resumo.agendados}</dd></div>
        <div><dt>A receber</dt><dd>${pet:moeda(resumo.valorAReceber)}</dd></div>
        <div><dt>Recebido no mês</dt><dd>${pet:moeda(resumo.recebidoNoMes)}</dd></div>
        <div><dt>Clientes</dt><dd>${resumo.totalClientes}</dd></div>
        <div><dt>Animais</dt><dd>${resumo.totalAnimais}</dd></div>
    </dl>

    <div class="painel">
        <section aria-label="Atendimentos de hoje">
            <c:choose>
                <c:when test="${empty agenda}">
                    <p class="vazio">Nenhum atendimento marcado para hoje.
                        <a href="${ctx}/atendimentos?acao=novo">Agende o primeiro</a>.</p>
                </c:when>
                <c:otherwise>
                    <ol class="agenda">
                        <c:forEach items="${agenda}" var="a">
                            <li class="agenda-${fn:toLowerCase(a.status)}">
                                <a href="${ctx}/atendimentos?acao=detalhe&amp;id=${a.idAtendimento}">
                                    <span class="agenda-hora">${pet:hora(a.horario)}</span>
                                    <span class="agenda-pet">
                                        <strong><c:out value="${a.animal.nome}"/></strong>
                                        <span class="mudo"><c:out value="${a.animal.especie}"/>, tutor <c:out value="${a.animal.cliente.nome}"/></span>
                                    </span>
                                    <span class="selo selo-${fn:toLowerCase(a.status)}">${a.status.descricao}</span>
                                </a>
                            </li>
                        </c:forEach>
                    </ol>
                </c:otherwise>
            </c:choose>
        </section>

        <section aria-labelledby="titulo-aniversarios">
            <h2 id="titulo-aniversarios">Aniversariantes do mês</h2>
            <c:choose>
                <c:when test="${empty aniversariantes}">
                    <p class="mudo">Nenhum animal faz aniversário neste mês.</p>
                </c:when>
                <c:otherwise>
                    <ul class="lista-simples">
                        <c:forEach items="${aniversariantes}" var="an">
                            <li>
                                <span>
                                    <a href="${ctx}/animais?acao=detalhe&amp;id=${an.idAnimal}"><c:out value="${an.nome}"/></a>
                                    <span class="mudo">faz ${hoje.year - an.dataNascimento.year} anos</span>
                                </span>
                                <span class="num">dia ${an.dataNascimento.dayOfMonth}</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</t:layout>
