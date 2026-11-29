package com.mycompany.petshop.controller;

import com.mycompany.petshop.dao.AnimalDAO;
import com.mycompany.petshop.dao.ClienteDAO;
import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.model.Cliente;
import com.mycompany.petshop.util.Validador;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/** CRUD de clientes. GET: listar, novo, editar, detalhe. POST: salvar, excluir. */
@WebServlet(name = "ClienteController", urlPatterns = "/clientes")
public class ClienteController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final AnimalDAO animalDAO = new AnimalDAO();

    @Override
    protected void tratarGet(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (acao) {
            case "listar" -> {
                req.setAttribute("clientes", clienteDAO.listarTodos());
                encaminhar(req, resp, "clientes/lista.jsp");
            }
            case "novo" -> {
                req.setAttribute("cliente", new Cliente());
                encaminhar(req, resp, "clientes/form.jsp");
            }
            case "editar" -> {
                req.setAttribute("cliente", buscarOuFalhar(req));
                encaminhar(req, resp, "clientes/form.jsp");
            }
            case "detalhe" -> {
                Cliente cliente = buscarOuFalhar(req);
                cliente.setAnimais(animalDAO.listarPorCliente(cliente.getIdCliente()));
                req.setAttribute("cliente", cliente);
                encaminhar(req, resp, "clientes/detalhe.jsp");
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
                clienteDAO.excluir(parametroId(req, "id"));
                sucesso(req, "Cliente excluído com sucesso.");
                redirecionar(req, resp, "/clientes");
            }
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void salvar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Cliente cliente = new Cliente();
        try {
            preencher(cliente, req);
            cliente.validar();
            boolean novo = cliente.isNovo();
            if (novo) {
                cliente.setDataCadastro(LocalDate.now());
                clienteDAO.inserir(cliente);
            } else {
                clienteDAO.atualizar(cliente);
            }
            sucesso(req, novo ? "Cliente cadastrado com sucesso." : "Cliente atualizado com sucesso.");
            redirecionar(req, resp, "/clientes?acao=detalhe&id=" + cliente.getIdCliente());
        } catch (RegraNegocioException e) {
            mostrarErros(req, e);
            req.setAttribute("cliente", cliente);
            encaminhar(req, resp, "clientes/form.jsp");
        }
    }

    private void preencher(Cliente c, HttpServletRequest req) {
        Integer id = idOpcional(req, "id");
        c.setIdCliente(id == null ? 0 : id);
        c.setNome(texto(req, "nome"));
        c.setCpf(Validador.somenteDigitos(texto(req, "cpf")));
        c.setTelefone(Validador.somenteDigitos(texto(req, "telefone")));
        c.setEmail(texto(req, "email"));
        c.setDataNascimento(data(req, "dataNascimento", "Data de nascimento"));
        c.setEndereco(texto(req, "endereco"));
        c.setNumero(texto(req, "numero"));
        c.setBairro(texto(req, "bairro"));
        c.setCidade(texto(req, "cidade"));
        c.setCep(Validador.somenteDigitos(texto(req, "cep")));
    }

    private Cliente buscarOuFalhar(HttpServletRequest req) {
        Cliente cliente = clienteDAO.buscarPorId(parametroId(req, "id"));
        if (cliente == null) {
            throw new RegraNegocioException("Cliente não encontrado.");
        }
        return cliente;
    }
}
