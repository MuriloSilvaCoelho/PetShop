<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="${animal.novo ? 'Novo animal' : 'Editar animal'}" menu="animais">
    <header class="pagina-topo">
        <h1>${animal.novo ? 'Novo animal' : 'Editar animal'}</h1>
    </header>

    <c:if test="${empty clientes}">
        <p class="vazio">Para cadastrar um animal, primeiro cadastre o tutor.
            <a href="${ctx}/clientes?acao=novo">Novo cliente</a></p>
    </c:if>

    <form method="post" action="${ctx}/animais" class="formulario">
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="acao" value="salvar">
        <c:if test="${not animal.novo}"><input type="hidden" name="id" value="${animal.idAnimal}"></c:if>

        <div class="grade-form">
            <div class="campo">
                <label for="nome">Nome do animal</label>
                <input id="nome" name="nome" type="text" required maxlength="80" value="${fn:escapeXml(animal.nome)}">
            </div>
            <div class="campo">
                <label for="idCliente">Tutor</label>
                <select id="idCliente" name="idCliente" required>
                    <option value="">Selecione...</option>
                    <c:forEach items="${clientes}" var="c">
                        <option value="${c.idCliente}" ${animal.cliente.idCliente == c.idCliente ? 'selected' : ''}><c:out value="${c.nome}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="especie">Espécie</label>
                <input id="especie" name="especie" type="text" required maxlength="40" list="lista-especies" value="${fn:escapeXml(animal.especie)}">
                <datalist id="lista-especies">
                    <option value="Cachorro"><option value="Gato"><option value="Coelho"><option value="Ave"><option value="Hamster">
                </datalist>
            </div>
            <div class="campo">
                <label for="raca">Raça</label>
                <input id="raca" name="raca" type="text" maxlength="60" value="${fn:escapeXml(animal.raca)}">
            </div>
            <div class="campo">
                <label for="sexo">Sexo</label>
                <select id="sexo" name="sexo" required>
                    <option value="">Selecione...</option>
                    <c:forEach items="${sexos}" var="s">
                        <option value="${s}" ${animal.sexo == s ? 'selected' : ''}>${s.descricao}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="porte">Porte</label>
                <select id="porte" name="porte" required>
                    <option value="">Selecione...</option>
                    <c:forEach items="${portes}" var="p">
                        <option value="${p}" ${animal.porte == p ? 'selected' : ''}>${p.descricao}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="campo">
                <label for="dataNascimento">Data de nascimento</label>
                <input id="dataNascimento" name="dataNascimento" type="date" value="${animal.dataNascimento}">
                <p class="ajuda">Se não souber, use uma data aproximada ou deixe em branco.</p>
            </div>
            <div class="campo">
                <label for="peso">Peso (kg)</label>
                <input id="peso" name="peso" type="number" required min="0.01" max="200" step="0.01" value="${animal.peso}">
            </div>
            <div class="campo">
                <label for="cor">Cor</label>
                <input id="cor" name="cor" type="text" maxlength="40" value="${fn:escapeXml(animal.cor)}">
            </div>
            <div class="campo">
                <label for="alergias">Alergias</label>
                <input id="alergias" name="alergias" type="text" maxlength="255" value="${fn:escapeXml(animal.alergias)}">
            </div>
            <div class="campo campo-largo">
                <label for="observacoes">Observações</label>
                <textarea id="observacoes" name="observacoes" maxlength="1000"><c:out value="${animal.observacoes}"/></textarea>
            </div>
        </div>

        <div class="acoes-form">
            <button type="submit" class="botao botao-primario">Salvar animal</button>
            <a class="botao" href="${ctx}/animais">Cancelar</a>
        </div>
    </form>
</t:layout>
