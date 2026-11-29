package com.mycompany.petshop.controller;

import com.mycompany.petshop.dao.AnimalDAO;
import com.mycompany.petshop.dao.AtendimentoDAO;
import com.mycompany.petshop.dao.ClienteDAO;
import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.model.Animal;
import com.mycompany.petshop.model.Cliente;
import com.mycompany.petshop.model.enums.Porte;
import com.mycompany.petshop.model.enums.Sexo;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** CRUD de animais. GET: listar, novo, editar, detalhe. POST: salvar, excluir. */
@WebServlet(name = "AnimalController", urlPatterns = "/animais")
public class AnimalController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final AnimalDAO animalDAO = new AnimalDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final AtendimentoDAO atendimentoDAO = new AtendimentoDAO();

    @Override
    protected void tratarGet(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        switch (acao) {
            case "listar" -> {
                req.setAttribute("animais", animalDAO.listarTodos());
                encaminhar(req, resp, "animais/lista.jsp");
            }
            case "novo" -> {
                Animal animal = new Animal();
                Integer idCliente = idOpcional(req, "idCliente");   // vem do botão "Cadastrar animal" do cliente
                if (idCliente != null) {
                    Cliente tutor = new Cliente();
                    tutor.setIdCliente(idCliente);
                    animal.setCliente(tutor);
                }
                exibirFormulario(req, resp, animal);
            }
            case "editar" -> exibirFormulario(req, resp, buscarOuFalhar(req));
            case "detalhe" -> {
                Animal animal = buscarOuFalhar(req);
                req.setAttribute("animal", animal);
                req.setAttribute("atendimentos", atendimentoDAO.listarPorAnimal(animal.getIdAnimal()));
                encaminhar(req, resp, "animais/detalhe.jsp");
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
                animalDAO.excluir(parametroId(req, "id"));
                sucesso(req, "Animal excluído com sucesso.");
                redirecionar(req, resp, "/animais");
            }
            default -> resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void salvar(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Animal animal = new Animal();
        try {
            preencher(animal, req);
            animal.validar();
            boolean novo = animal.isNovo();
            if (novo) {
                animalDAO.inserir(animal);
            } else {
                animalDAO.atualizar(animal);
            }
            sucesso(req, novo ? "Animal cadastrado com sucesso." : "Animal atualizado com sucesso.");
            redirecionar(req, resp, "/animais?acao=detalhe&id=" + animal.getIdAnimal());
        } catch (RegraNegocioException e) {
            mostrarErros(req, e);
            exibirFormulario(req, resp, animal);
        }
    }

    private void exibirFormulario(HttpServletRequest req, HttpServletResponse resp, Animal animal)
            throws ServletException, IOException {
        req.setAttribute("animal", animal);
        req.setAttribute("clientes", clienteDAO.listarTodos());
        req.setAttribute("sexos", Sexo.values());
        req.setAttribute("portes", Porte.values());
        encaminhar(req, resp, "animais/form.jsp");
    }

    private void preencher(Animal a, HttpServletRequest req) {
        Integer id = idOpcional(req, "id");
        a.setIdAnimal(id == null ? 0 : id);
        a.setNome(texto(req, "nome"));
        a.setEspecie(texto(req, "especie"));
        a.setRaca(texto(req, "raca"));
        a.setSexo(enumeracao(req, "sexo", Sexo.class, "Sexo"));
        a.setDataNascimento(data(req, "dataNascimento", "Data de nascimento"));
        a.setPeso(decimal(req, "peso", "Peso"));
        a.setCor(texto(req, "cor"));
        a.setPorte(enumeracao(req, "porte", Porte.class, "Porte"));
        a.setObservacoes(texto(req, "observacoes"));
        a.setAlergias(texto(req, "alergias"));
        Integer idCliente = idOpcional(req, "idCliente");
        if (idCliente != null) {
            Cliente tutor = new Cliente();
            tutor.setIdCliente(idCliente);
            a.setCliente(tutor);
        }
    }

    private Animal buscarOuFalhar(HttpServletRequest req) {
        Animal animal = animalDAO.buscarPorId(parametroId(req, "id"));
        if (animal == null) {
            throw new RegraNegocioException("Animal não encontrado.");
        }
        return animal;
    }
}
