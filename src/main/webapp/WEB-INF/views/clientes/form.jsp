<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="pet" uri="/WEB-INF/petshop.tld" %>
<t:layout titulo="${cliente.novo ? 'Novo cliente' : 'Editar cliente'}" menu="clientes">
    <header class="pagina-topo">
        <h1>${cliente.novo ? 'Novo cliente' : 'Editar cliente'}</h1>
    </header>

    <form method="post" action="${ctx}/clientes" class="formulario">
        <input type="hidden" name="_csrf" value="${csrf}">
        <input type="hidden" name="acao" value="salvar">
        <c:if test="${not cliente.novo}"><input type="hidden" name="id" value="${cliente.idCliente}"></c:if>

        <div class="grade-form">
            <div class="campo campo-largo">
                <label for="nome">Nome completo</label>
                <input id="nome" name="nome" type="text" required maxlength="120" autocomplete="name" value="${fn:escapeXml(cliente.nome)}">
            </div>
            <div class="campo">
                <label for="cpf">CPF</label>
                <input id="cpf" name="cpf" type="text" required inputmode="numeric" maxlength="14" data-mascara="cpf"
                       placeholder="000.000.000-00" value="${fn:escapeXml(pet:cpf(cliente.cpf))}">
            </div>
            <div class="campo">
                <label for="dataNascimento">Data de nascimento</label>
                <input id="dataNascimento" name="dataNascimento" type="date" required value="${cliente.dataNascimento}">
            </div>
            <div class="campo">
                <label for="telefone">Telefone com DDD</label>
                <input id="telefone" name="telefone" type="text" inputmode="tel" maxlength="15" data-mascara="telefone"
                       placeholder="(11) 90000-0000" autocomplete="tel" value="${fn:escapeXml(pet:telefone(cliente.telefone))}">
            </div>
            <div class="campo">
                <label for="email">E-mail</label>
                <input id="email" name="email" type="email" maxlength="120" autocomplete="email" value="${fn:escapeXml(cliente.email)}">
            </div>
            <div class="campo">
                <label for="cep">CEP</label>
                <input id="cep" name="cep" type="text" inputmode="numeric" maxlength="9" data-mascara="cep"
                       placeholder="00000-000" value="${fn:escapeXml(pet:cep(cliente.cep))}">
                <p class="ajuda">Ao sair do campo, preenchemos o endereço para você.</p>
            </div>
            <div class="campo campo-largo">
                <label for="endereco">Endereço</label>
                <input id="endereco" name="endereco" type="text" maxlength="150" value="${fn:escapeXml(cliente.endereco)}">
            </div>
            <div class="campo">
                <label for="numero">Número</label>
                <input id="numero" name="numero" type="text" maxlength="10" value="${fn:escapeXml(cliente.numero)}">
            </div>
            <div class="campo">
                <label for="bairro">Bairro</label>
                <input id="bairro" name="bairro" type="text" maxlength="80" value="${fn:escapeXml(cliente.bairro)}">
            </div>
            <div class="campo">
                <label for="cidade">Cidade</label>
                <input id="cidade" name="cidade" type="text" maxlength="80" value="${fn:escapeXml(cliente.cidade)}">
            </div>
        </div>

        <div class="acoes-form">
            <button type="submit" class="botao botao-primario">Salvar cliente</button>
            <a class="botao" href="${ctx}/clientes">Cancelar</a>
        </div>
    </form>
</t:layout>
