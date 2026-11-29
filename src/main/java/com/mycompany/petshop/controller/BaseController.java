package com.mycompany.petshop.controller;

import com.mycompany.petshop.exception.RegraNegocioException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Base dos controllers (camada Controller do MVC).
 *
 * Padrão adotado:
 * - GET só exibe telas (parâmetro "acao"); nada é gravado por GET;
 * - POST executa as alterações e termina em redirecionamento (Post-Redirect-Get),
 *   evitando reenvio duplicado de formulário;
 * - erros técnicos vão para o log e o usuário recebe uma página genérica.
 */
public abstract class BaseController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    protected static final Logger LOG = Logger.getLogger(BaseController.class.getName());

    private static final String FLASH = "flash";
    private static final String RAIZ_VIEWS = "/WEB-INF/views/";

    /** Mensagem exibida uma única vez na tela seguinte (sucesso ou erro). */
    public static final class Flash implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String tipo;
        private final List<String> mensagens;

        public Flash(String tipo, List<String> mensagens) {
            this.tipo = tipo;
            this.mensagens = List.copyOf(mensagens);
        }

        public String getTipo() { return tipo; }
        public List<String> getMensagens() { return mensagens; }
    }

    protected abstract void tratarGet(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException;

    protected void tratarPost(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    @Override
    protected final void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        despachar(req, resp, false);
    }

    @Override
    protected final void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        despachar(req, resp, true);
    }

    private void despachar(HttpServletRequest req, HttpServletResponse resp, boolean post)
            throws ServletException, IOException {
        String acao = req.getParameter("acao");
        boolean listagem = !post && (acao == null || "listar".equals(acao));
        try {
            if (post) {
                tratarPost(acao == null ? "" : acao, req, resp);
            } else {
                tratarGet(acao == null ? "listar" : acao, req, resp);
            }
        } catch (RegraNegocioException e) {
            if (listagem || resp.isCommitted()) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            } else {
                guardarFlash(req, "erro", e.getErros());
                redirecionar(req, resp, req.getServletPath());
            }
        } catch (RuntimeException e) {
            // Detalhes técnicos só no log do servidor; o usuário não vê stack trace nem SQL.
            LOG.log(Level.SEVERE, "Falha ao processar " + req.getMethod() + " " + req.getServletPath(), e);
            if (!resp.isCommitted()) {
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
        }
    }

    // ------------------------------------------------------------------ navegação

    /** Encaminha para uma página em /WEB-INF/views (inacessível diretamente pelo navegador). */
    protected void encaminhar(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        if (req.getAttribute(FLASH) == null) {
            HttpSession sessao = req.getSession(false);
            if (sessao != null && sessao.getAttribute(FLASH) != null) {
                req.setAttribute(FLASH, sessao.getAttribute(FLASH));
                sessao.removeAttribute(FLASH);
            }
        }
        req.getRequestDispatcher(RAIZ_VIEWS + view).forward(req, resp);
    }

    /** Redireciona para um caminho interno da aplicação (nunca para URLs vindas do usuário). */
    protected void redirecionar(HttpServletRequest req, HttpServletResponse resp, String caminho) throws IOException {
        resp.sendRedirect(req.getContextPath() + caminho);
    }

    protected void sucesso(HttpServletRequest req, String mensagem) {
        guardarFlash(req, "sucesso", List.of(mensagem));
    }

    private void guardarFlash(HttpServletRequest req, String tipo, List<String> mensagens) {
        req.getSession().setAttribute(FLASH, new Flash(tipo, mensagens));
    }

    /** Mostra os erros na própria tela do formulário (sem redirecionar, para manter o que foi digitado). */
    protected void mostrarErros(HttpServletRequest req, RegraNegocioException e) {
        req.setAttribute(FLASH, new Flash("erro", e.getErros()));
    }

    // ------------------------------------------------------------------ leitura de parâmetros

    /** Texto sem espaços nas pontas; vazio vira null. */
    protected String texto(HttpServletRequest req, String nome) {
        String valor = req.getParameter(nome);
        if (valor == null) {
            return null;
        }
        valor = valor.trim();
        return valor.isEmpty() ? null : valor;
    }

    protected int parametroId(HttpServletRequest req, String nome) {
        Integer id = idOpcional(req, nome);
        if (id == null) {
            throw new RegraNegocioException("Identificador não informado.");
        }
        return id;
    }

    protected Integer idOpcional(HttpServletRequest req, String nome) {
        String valor = texto(req, nome);
        if (valor == null) {
            return null;
        }
        try {
            int id = Integer.parseInt(valor);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException e) {
            // cai na exceção de negócio abaixo
        }
        throw new RegraNegocioException("Identificador inválido.");
    }

    protected Set<Integer> idsMarcados(HttpServletRequest req, String nome) {
        Set<Integer> ids = new LinkedHashSet<>();
        String[] valores = req.getParameterValues(nome);
        if (valores != null) {
            for (String valor : valores) {
                try {
                    ids.add(Integer.parseInt(valor.trim()));
                } catch (NumberFormatException e) {
                    throw new RegraNegocioException("Seleção inválida.");
                }
            }
        }
        return ids;
    }

    protected LocalDate data(HttpServletRequest req, String nome, String rotulo) {
        String valor = texto(req, nome);
        if (valor == null) {
            return null;
        }
        try {
            return LocalDate.parse(valor);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException(rotulo + " inválida.");
        }
    }

    protected LocalTime hora(HttpServletRequest req, String nome, String rotulo) {
        String valor = texto(req, nome);
        if (valor == null) {
            return null;
        }
        try {
            return LocalTime.parse(valor);
        } catch (DateTimeParseException e) {
            throw new RegraNegocioException(rotulo + " inválido.");
        }
    }

    /** Aceita "12.5" e "12,5"; arredonda para 2 casas. */
    protected BigDecimal decimal(HttpServletRequest req, String nome, String rotulo) {
        String valor = texto(req, nome);
        if (valor == null) {
            return null;
        }
        try {
            return new BigDecimal(valor.replace(',', '.')).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new RegraNegocioException(rotulo + " inválido.");
        }
    }

    /** Número inteiro; campo vazio vale 0 (a validação da entidade cuida do mínimo). */
    protected int inteiro(HttpServletRequest req, String nome, String rotulo) {
        String valor = texto(req, nome);
        if (valor == null) {
            return 0;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw new RegraNegocioException(rotulo + " inválido.");
        }
    }

    protected boolean marcado(HttpServletRequest req, String nome) {
        String valor = req.getParameter(nome);
        return "true".equals(valor) || "on".equals(valor);
    }

    protected <E extends Enum<E>> E enumeracao(HttpServletRequest req, String nome, Class<E> tipo, String rotulo) {
        String valor = texto(req, nome);
        if (valor == null) {
            return null;
        }
        try {
            return Enum.valueOf(tipo, valor);
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException(rotulo + " inválido.");
        }
    }
}
