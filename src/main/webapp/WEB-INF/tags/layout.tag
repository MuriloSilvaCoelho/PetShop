<%@ tag description="Estrutura comum de todas as telas: menu lateral, avisos e rodapé" pageEncoding="UTF-8" body-content="scriptless" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="menu" required="false" %>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${fn:escapeXml(titulo)} | Patas &amp; Cia</title>
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/img/favicon.svg">
    <link rel="stylesheet" href="${ctx}/assets/css/style.css">
    <script src="${ctx}/assets/js/app.js" defer></script>
</head>
<body>
<a class="pular" href="#conteudo">Pular para o conteúdo</a>
<div class="app">
    <aside class="lateral">
        <a class="marca" href="${ctx}/inicio">
            <svg class="marca-icone" viewBox="0 0 32 32" aria-hidden="true" focusable="false">
                <ellipse cx="16" cy="21" rx="8.5" ry="6.5" fill="currentColor"/>
                <circle cx="6.5" cy="13.5" r="3.2" fill="currentColor"/>
                <circle cx="12" cy="7.8" r="3.2" fill="currentColor"/>
                <circle cx="20" cy="7.8" r="3.2" fill="currentColor"/>
                <circle cx="25.5" cy="13.5" r="3.2" fill="currentColor"/>
            </svg>
            <span class="marca-nome">Patas &amp; Cia</span>
        </a>
        <nav class="menu" aria-label="Principal">
            <a href="${ctx}/inicio" ${menu == 'inicio' ? 'aria-current="page"' : ''}>Início</a>
            <a href="${ctx}/atendimentos" ${menu == 'atendimentos' ? 'aria-current="page"' : ''}>Atendimentos</a>
            <a href="${ctx}/pagamentos" ${menu == 'pagamentos' ? 'aria-current="page"' : ''}>Pagamentos</a>
            <a href="${ctx}/clientes" ${menu == 'clientes' ? 'aria-current="page"' : ''}>Clientes</a>
            <a href="${ctx}/animais" ${menu == 'animais' ? 'aria-current="page"' : ''}>Animais</a>
            <a href="${ctx}/servicos" ${menu == 'servicos' ? 'aria-current="page"' : ''}>Serviços</a>
        </nav>
        <p class="lateral-rodape">Aberto das 8h às 18h</p>
    </aside>

    <main id="conteudo" class="conteudo">
        <c:if test="${not empty flash}">
            <div class="aviso aviso-${flash.tipo}" role="${flash.tipo == 'erro' ? 'alert' : 'status'}">
                <ul>
                    <c:forEach items="${flash.mensagens}" var="mensagem">
                        <li><c:out value="${mensagem}"/></li>
                    </c:forEach>
                </ul>
            </div>
        </c:if>
        <jsp:doBody/>
    </main>
</div>
</body>
</html>
