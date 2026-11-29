package com.mycompany.petshop.controller;

import com.mycompany.petshop.dao.PagamentoDAO;
import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.model.Pagamento;
import com.mycompany.petshop.model.enums.FormaPagamento;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Cobrança. O pagamento é criado automaticamente com o atendimento; aqui ele é consultado,
 * confirmado, cancelado ou tem a forma de pagamento alterada (somente enquanto pendente).
 *
 * GET: listar, detalhe. POST: confirmar, cancelar, forma.
 */
@WebServlet(name = "PagamentoController", urlPatterns = "/pagamentos")
public class PagamentoController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final PagamentoDAO pagamentoDAO = new PagamentoDAO();

    @Override
    protected void tratarGet(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (acao) {
            case "listar" -> {
                req.setAttribute("pagamentos", pagamentoDAO.listarTodos());
                encaminhar(req, resp, "pagamentos/lista.jsp");
            }
            case "detalhe" -> {
                req.setAttribute("pagamento", buscarOuFalhar(req));
                req.setAttribute("formas", FormaPagamento.values());
                encaminhar(req, resp, "pagamentos/detalhe.jsp");
            }
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Override
    protected void tratarPost(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Pagamento pagamento;
        String mensagem;
        switch (acao) {
            case "confirmar" -> {
                pagamento = buscarOuFalhar(req);
                pagamento.confirmar();
                mensagem = "Pagamento confirmado.";
            }
            case "cancelar" -> {
                pagamento = buscarOuFalhar(req);
                pagamento.cancelar();
                mensagem = "Pagamento cancelado.";
            }
            case "forma" -> {
                pagamento = buscarOuFalhar(req);
                pagamento.alterarForma(enumeracao(req, "formaPagamento", FormaPagamento.class, "Forma de pagamento"));
                mensagem = "Forma de pagamento atualizada.";
            }
            default -> {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }
        pagamentoDAO.atualizar(pagamento);
        sucesso(req, mensagem);
        redirecionar(req, resp, "/pagamentos?acao=detalhe&id=" + pagamento.getIdPagamento());
    }

    private Pagamento buscarOuFalhar(HttpServletRequest req) {
        Pagamento pagamento = pagamentoDAO.buscarPorId(parametroId(req, "id"));
        if (pagamento == null) {
            throw new RegraNegocioException("Pagamento não encontrado.");
        }
        return pagamento;
    }
}
