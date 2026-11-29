package com.mycompany.petshop.controller;

import com.mycompany.petshop.dao.ServicoDAO;
import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.model.Servico;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/** CRUD de serviços. GET: listar, novo, editar. POST: salvar, excluir, alternar (ativa/desativa). */
@WebServlet(name = "ServicoController", urlPatterns = "/servicos")
public class ServicoController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final ServicoDAO servicoDAO = new ServicoDAO();

    @Override
    protected void tratarGet(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (acao) {
            case "listar" -> {
                req.setAttribute("servicos", servicoDAO.listarTodos());
                encaminhar(req, resp, "servicos/lista.jsp");
            }
            case "novo" -> {
                req.setAttribute("servico", new Servico());
                encaminhar(req, resp, "servicos/form.jsp");
            }
            case "editar" -> {
                req.setAttribute("servico", buscarOuFalhar(req));
                encaminhar(req, resp, "servicos/form.jsp");
            }
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Override
    protected void tratarPost(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (acao) {
            case "salvar" -> salvar(req, resp);
            case "excluir" -> {
                servicoDAO.excluir(parametroId(req, "id"));
                sucesso(req, "Serviço excluído com sucesso.");
                redirecionar(req, resp, "/servicos");
            }
            case "alternar" -> {
                Servico servico = buscarOuFalhar(req);
                boolean novoEstado = !servico.isAtivo();
                servicoDAO.alterarAtivo(servico.getIdServico(), novoEstado);
                sucesso(req, novoEstado ? "Serviço ativado." : "Serviço desativado.");
                redirecionar(req, resp, "/servicos");
            }
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void salvar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Servico servico = new Servico();
        try {
            Integer id = idOpcional(req, "id");
            servico.setIdServico(id == null ? 0 : id);
            servico.setNome(texto(req, "nome"));
            servico.setCategoria(texto(req, "categoria"));
            servico.setDescricao(texto(req, "descricao"));
            servico.setValor(decimal(req, "valor", "Valor"));
            servico.setDuracaoMinutos(inteiro(req, "duracaoMinutos", "Duração"));
            servico.setAtivo(marcado(req, "ativo"));
            servico.validar();

            boolean novo = servico.isNovo();
            if (novo) {
                servico.setDataCadastro(LocalDate.now());
                servicoDAO.inserir(servico);
            } else {
                servicoDAO.atualizar(servico);
            }
            sucesso(req, novo ? "Serviço cadastrado com sucesso." : "Serviço atualizado com sucesso.");
            redirecionar(req, resp, "/servicos");
        } catch (RegraNegocioException e) {
            mostrarErros(req, e);
            req.setAttribute("servico", servico);
            encaminhar(req, resp, "servicos/form.jsp");
        }
    }

    private Servico buscarOuFalhar(HttpServletRequest req) {
        Servico servico = servicoDAO.buscarPorId(parametroId(req, "id"));
        if (servico == null) {
            throw new RegraNegocioException("Serviço não encontrado.");
        }
        return servico;
    }
}
