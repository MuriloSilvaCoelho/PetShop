<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="${servico.novo ? 'Novo serviço' : 'Editar serviço'}" menu="servicos">
    <header class="pagina-topo">
        <h1>${servico.novo ? 'Novo serviço' : 'Editar serviço'}</h1>
    </header>

    <form method="post" action="${ctx}/servicos" class="formulario">
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="acao" value="salvar">
        <c:if test="${not servico.novo}"><input type="hidden" name="id" value="${servico.idServico}"></c:if>

        <div class="grade-form">
            <div class="campo campo-largo">
                <label for="nome">Nome do serviço</label>
                <input id="nome" name="nome" type="text" required maxlength="80" value="${fn:escapeXml(servico.nome)}">
            </div>
            <div class="campo">
                <label for="categoria">Categoria</label>
                <input id="categoria" name="categoria" type="text" required maxlength="40" list="lista-categorias" value="${fn:escapeXml(servico.categoria)}">
                <datalist id="lista-categorias">
                    <option value="Banho e tosa"><option value="Veterinário"><option value="Estética"><option value="Hospedagem">
                </datalist>
            </div>
            <div class="campo">
                <label for="valor">Valor (R$)</label>
                <input id="valor" name="valor" type="number" required min="0" max="99999.99" step="0.01" value="${servico.valor}">
            </div>
            <div class="campo">
                <label for="duracaoMinutos">Duração (minutos)</label>
                <input id="duracaoMinutos" name="duracaoMinutos" type="number" required min="1" max="600" step="1"
                       value="${servico.duracaoMinutos > 0 ? servico.duracaoMinutos : ''}">
            </div>
            <div class="campo campo-largo">
                <label for="descricao">Descrição</label>
                <input id="descricao" name="descricao" type="text" maxlength="255" value="${fn:escapeXml(servico.descricao)}">
            </div>
            <div class="campo campo-largo">
                <label class="marcar">
                    <input type="checkbox" name="ativo" value="true" ${servico.ativo ? 'checked' : ''}>
                    Serviço ativo (aparece na hora de agendar)
                </label>
            </div>
        </div>

        <div class="acoes-form">
            <button type="submit" class="botao botao-primario">Salvar serviço</button>
            <a class="botao" href="${ctx}/servicos">Cancelar</a>
        </div>
    </form>
</t:layout>
