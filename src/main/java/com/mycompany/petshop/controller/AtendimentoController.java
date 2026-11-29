package com.mycompany.petshop.controller;

import com.mycompany.petshop.dao.AnimalDAO;
import com.mycompany.petshop.dao.AtendimentoDAO;
import com.mycompany.petshop.dao.ServicoDAO;
import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.model.Animal;
import com.mycompany.petshop.model.Atendimento;
import com.mycompany.petshop.model.ItemAtendimento;
import com.mycompany.petshop.model.Servico;
import com.mycompany.petshop.model.enums.FormaPagamento;
import com.mycompany.petshop.model.enums.StatusAtendimento;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Agendamento e acompanhamento de atendimentos.
 *
 * Processo de negócio automatizado: ao salvar, o servidor busca o preço de cada serviço no
 * banco, calcula o valor total sozinho (o valor nunca vem do formulário) e gera o pagamento
 * pendente. Ao cancelar o atendimento, o pagamento pendente é cancelado junto.
 *
 * GET: listar, novo, editar, detalhe. POST: salvar, status, excluir.
 */
@WebServlet(name = "AtendimentoController", urlPatterns = "/atendimentos")
public class AtendimentoController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final AtendimentoDAO atendimentoDAO = new AtendimentoDAO();
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final ServicoDAO servicoDAO = new ServicoDAO();

    @Override
    protected void tratarGet(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (acao) {
            case "listar" -> {
                StatusAtendimento filtro = enumeracao(req, "status", StatusAtendimento.class, "Status");
                List<Atendimento> lista = atendimentoDAO.listarTodos();
                if (filtro != null) {
                    lista = lista.stream().filter(a -> a.getStatus() == filtro).toList();
                }
                req.setAttribute("atendimentos", lista);
                req.setAttribute("filtro", filtro);
                req.setAttribute("statusLista", StatusAtendimento.values());
                encaminhar(req, resp, "atendimentos/lista.jsp");
            }
            case "novo" -> {
                Atendimento atendimento = new Atendimento();
                atendimento.setDataAtendimento(LocalDate.now());
                atendimento.gerarPagamento(FormaPagamento.PIX);   // só para pré-selecionar a forma na tela
                Integer idAnimal = idOpcional(req, "idAnimal");   // vem do botão "Agendar atendimento" do animal
                if (idAnimal != null) {
                    Animal animal = new Animal();
                    animal.setIdAnimal(idAnimal);
                    atendimento.setAnimal(animal);
                }
                exibirFormulario(req, resp, atendimento, new LinkedHashSet<>(), null);
            }
            case "editar" -> {
                Atendimento atendimento = buscarOuFalhar(req);
                exigirEditavel(atendimento);
                exibirFormulario(req, resp, atendimento, idsDosItens(atendimento), atendimento);
            }
            case "detalhe" -> {
                req.setAttribute("atendimento", buscarOuFalhar(req));
                encaminhar(req, resp, "atendimentos/detalhe.jsp");
            }
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Override
    protected void tratarPost(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (acao) {
            case "salvar" -> salvar(req, resp);
            case "status" -> {
                Atendimento atendimento = buscarOuFalhar(req);
                StatusAtendimento novo = enumeracao(req, "novoStatus", StatusAtendimento.class, "Status");
                atendimento.alterarStatus(novo);   // lança exceção se a transição não for permitida
                atendimentoDAO.atualizarStatus(atendimento.getIdAtendimento(), novo);
                sucesso(req, "Atendimento " + novo.getDescricao().toLowerCase() + ".");
                redirecionar(req, resp, "/atendimentos?acao=detalhe&id=" + atendimento.getIdAtendimento());
            }
            case "excluir" -> {
                Atendimento atendimento = buscarOuFalhar(req);
                if (!atendimento.podeExcluir()) {
                    throw new RegraNegocioException("Atendimento com pagamento aprovado não pode ser excluído.");
                }
                atendimentoDAO.excluir(atendimento.getIdAtendimento());
                sucesso(req, "Atendimento excluído com sucesso.");
                redirecionar(req, resp, "/atendimentos");
            }
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void salvar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Integer idExistente = idOpcional(req, "id");
        Atendimento original = null;
        if (idExistente != null) {
            original = buscarPorIdOuFalhar(idExistente);
            exigirEditavel(original);
        }

        Atendimento atendimento = new Atendimento();
        Set<Integer> idsServicos = new LinkedHashSet<>();
        try {
            if (original != null) {
                atendimento.setIdAtendimento(original.getIdAtendimento());
                atendimento.setStatus(original.getStatus());
            }
            Integer idAnimal = idOpcional(req, "idAnimal");
            if (idAnimal != null) {
                Animal animal = new Animal();
                animal.setIdAnimal(idAnimal);
                atendimento.setAnimal(animal);
            }
            atendimento.setDataAtendimento(data(req, "dataAtendimento", "Data"));
            atendimento.setHorario(hora(req, "horario", "Horário"));
            atendimento.setObservacoes(texto(req, "observacoes"));
            idsServicos.addAll(idsMarcados(req, "servicos"));

            // Preço sempre vem do banco; o total é calculado aqui, nunca recebido do navegador.
            adicionarServicos(atendimento, idsServicos, original);
            atendimento.calcularValorTotal();
            atendimento.gerarPagamento(enumeracao(req, "formaPagamento", FormaPagamento.class, "Forma de pagamento"));
            atendimento.validar(atendimento.isNovo());

            boolean novo = atendimento.isNovo();
            if (novo) {
                atendimentoDAO.inserir(atendimento);   // atendimento + itens + pagamento pendente, em transação
            } else {
                atendimentoDAO.atualizar(atendimento);
            }
            sucesso(req, novo ? "Atendimento agendado. O pagamento pendente foi gerado automaticamente."
                    : "Atendimento atualizado.");
            redirecionar(req, resp, "/atendimentos?acao=detalhe&id=" + atendimento.getIdAtendimento());
        } catch (RegraNegocioException e) {
            mostrarErros(req, e);
            exibirFormulario(req, resp, atendimento, idsServicos, original);
        }
    }

    /** Serviço inativo só é aceito se já fazia parte do atendimento que está sendo editado. */
    private void adicionarServicos(Atendimento atendimento, Set<Integer> ids, Atendimento original) {
        Set<Integer> jaContratados = original == null ? Set.of() : idsDosItens(original);
        List<Servico> encontrados = servicoDAO.buscarPorIds(ids);
        if (encontrados.size() != ids.size()) {
            throw new RegraNegocioException("Um dos serviços selecionados não existe mais.");
        }
        for (Servico servico : encontrados) {
            if (!servico.isAtivo() && !jaContratados.contains(servico.getIdServico())) {
                throw new RegraNegocioException("O serviço \"" + servico.getNome()
                        + "\" está inativo e não pode ser contratado.");
            }
            atendimento.adicionarServico(servico);
        }
    }

    private void exibirFormulario(HttpServletRequest req, HttpServletResponse resp, Atendimento atendimento,
                                  Set<Integer> idsSelecionados, Atendimento original)
            throws ServletException, IOException {
        List<Servico> servicos = new ArrayList<>(servicoDAO.listarAtivos());
        if (original != null) {
            Set<Integer> exibidos = servicos.stream().map(Servico::getIdServico).collect(Collectors.toSet());
            for (ItemAtendimento item : original.getItens()) {
                if (!exibidos.contains(item.getServico().getIdServico())) {
                    servicos.add(item.getServico());   // serviço já contratado que depois foi desativado
                }
            }
        }
        req.setAttribute("atendimento", atendimento);
        req.setAttribute("animais", animalDAO.listarTodos());
        req.setAttribute("servicos", servicos);
        req.setAttribute("selecionados", idsSelecionados);
        req.setAttribute("formas", FormaPagamento.values());
        encaminhar(req, resp, "atendimentos/form.jsp");
    }

    private Set<Integer> idsDosItens(Atendimento atendimento) {
        return atendimento.getItens().stream()
                .map(i -> i.getServico().getIdServico())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private void exigirEditavel(Atendimento atendimento) {
        if (!atendimento.podeEditar()) {
            throw new RegraNegocioException("Só é possível editar atendimentos agendados e sem pagamento aprovado.");
        }
    }

    private Atendimento buscarOuFalhar(HttpServletRequest req) {
        return buscarPorIdOuFalhar(parametroId(req, "id"));
    }

    private Atendimento buscarPorIdOuFalhar(int id) {
        Atendimento atendimento = atendimentoDAO.buscarPorId(id);
        if (atendimento == null) {
            throw new RegraNegocioException("Atendimento não encontrado.");
        }
        return atendimento;
    }
}
