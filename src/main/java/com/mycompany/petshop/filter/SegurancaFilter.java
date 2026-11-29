package com.mycompany.petshop.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Filtro único aplicado a todas as requisições. Neutraliza vulnerabilidades comuns:
 * - CSRF: toda requisição POST precisa carregar o token da sessão (campo _csrf);
 * - XSS/clickjacking/sniffing: cabeçalhos de segurança, incluindo Content-Security-Policy;
 * - cache de páginas com dados pessoais: desativado nas páginas dinâmicas;
 * - codificação: UTF-8 antes de qualquer leitura de parâmetro (acentos corretos).
 */
@WebFilter(filterName = "SegurancaFilter", urlPatterns = "/*")
public class SegurancaFilter implements Filter {

    private static final String ATRIBUTO_TOKEN = "csrfToken";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    // viacep.com.br: consulta de endereço pelo CEP (preenchimento automático no cadastro).
    private static final String CSP = "default-src 'self'; img-src 'self' data:; style-src 'self'; "
            + "script-src 'self'; connect-src 'self' https://viacep.com.br; form-action 'self'; "
            + "frame-ancestors 'none'; base-uri 'self'";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        aplicarCabecalhosDeSeguranca(resp);

        boolean arquivoEstatico = req.getServletPath().startsWith("/assets/");
        if (arquivoEstatico) {
            chain.doFilter(request, response);
            return;
        }

        resp.setHeader("Cache-Control", "no-store");
        req.setAttribute("ctx", req.getContextPath());

        HttpSession sessao = req.getSession(true);
        String token = (String) sessao.getAttribute(ATRIBUTO_TOKEN);
        if (token == null) {
            token = gerarToken();
            sessao.setAttribute(ATRIBUTO_TOKEN, token);
        }
        req.setAttribute("csrf", token);

        if ("POST".equalsIgnoreCase(req.getMethod()) && !tokenValido(req.getParameter("_csrf"), token)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }

    private void aplicarCabecalhosDeSeguranca(HttpServletResponse resp) {
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Referrer-Policy", "same-origin");
        resp.setHeader("Content-Security-Policy", CSP);
    }

    private String gerarToken() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** Comparação em tempo constante, para não vazar o token por diferença de tempo. */
    private boolean tokenValido(String recebido, String esperado) {
        return recebido != null && MessageDigest.isEqual(
                recebido.getBytes(StandardCharsets.UTF_8), esperado.getBytes(StandardCharsets.UTF_8));
    }
}
