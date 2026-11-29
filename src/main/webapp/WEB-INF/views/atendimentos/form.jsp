<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="${atendimento.novo ? 'Agendar atendimento' : 'Editar atendimento'}" menu="atendimentos">
    <header class="pagina-topo">
        <h1>${atendimento.novo ? 'Agendar atendimento' : 'Editar atendimento'}</h1>
    </header>

    <c:if test="${empty animais || empty servicos}">
        <p class="vazio">
            Para agendar é preciso ter pelo menos um
            <a href="${ctx}/animais?acao=novo">animal</a> e um
            <a href="${ctx}/servicos?acao=novo">serviço ativo</a> cadastrados.
        </p>
    </c:if>

    <form method="post" action="${ctx}/atendimentos" class="formulario">
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="acao" value="salvar">
        <c:if test="${not atendimento.novo}"><input type="hidden" name="id" value="${atendimento.idAtendimento}"></c:if>

        <div class="grade-form">
            <div class="campo campo-largo">
                <label for="idAnimal">Animal</label>
                <select id="idAnimal" name="idAnimal" required>
                    <option value="">Selecione...</option>
                    <c:forEach items="${animais}" var="an">
                        <option value="${an.idAnimal}" ${atendimento.animal.idAnimal == an.idAnimal ? 'selected' : ''}><c:out value="${an.nome}"/> (tutor: <c:out value="${an.cliente.nome}"/>)</option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="dataAtendimento">Data</label>
                <input id="dataAtendimento" name="dataAtendimento" type="date" required value="${atendimento.dataAtendimento}">
            </div>
            <div class="campo">
                <label for="horario">Horário</label>
                <input id="horario" name="horario" type="time" required min="08:00" max="18:00" step="900" value="${atendimento.horario}">
                <p class="ajuda">Funcionamos das 8h às 18h.</p>
            </div>

            <fieldset class="campo campo-largo">
                <legend>Serviços</legend>
                <div class="lista-servicos">
                    <c:forEach items="${servicos}" var="s">
                        <label class="opcao-servico">
                            <input type="checkbox" name="servicos" value="${s.idServico}" data-valor="${s.valor}" data-duracao="${s.duracaoMinutos}" ${selecionados.contains(s.idServico) ? 'checked' : ''}>
                            <span class="opcao-nome">
                                <strong><c:out value="${s.nome}"/></strong>
                                <span class="mudo"><c:out value="${s.categoria}"/>, ${s.duracaoMinutos} min<c:if test="${not s.ativo}"> (inativo, mantido neste atendimento)</c:if></span>
                            </span>
                            <span class="opcao-preco">${pet:moeda(s.valor)}</span>
                        </label>
                    </c:forEach>
                </div>
                <div class="total-box">
                    <span>Total estimado</span>
                    <strong id="total-estimado">R$ 0,00</strong>
                    <span id="duracao-estimada" class="mudo"></span>
                </div>
                <p class="ajuda">O valor final é calculado pelo sistema com os preços cadastrados. O pagamento pendente é criado automaticamente.</p>
            </fieldset>

            <div class="campo">
                <label for="formaPagamento">Forma de pagamento</label>
                <select id="formaPagamento" name="formaPagamento" required>
                    <option value="">Selecione...</option>
                    <c:forEach items="${formas}" var="f">
                        <option value="${f}" ${atendimento.pagamento.formaPagamento == f ? 'selected' : ''}>${f.descricao}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo campo-largo">
                <label for="observacoes">Observações</label>
                <textarea id="observacoes" name="observacoes" maxlength="1000"><c:out value="${atendimento.observacoes}"/></textarea>
            </div>
        </div>

        <div class="acoes-form">
            <button type="submit" class="botao botao-primario">${atendimento.novo ? 'Agendar atendimento' : 'Salvar alterações'}</button>
            <a class="botao" href="${ctx}/atendimentos">Cancelar</a>
        </div>
    </form>
</t:layout>
