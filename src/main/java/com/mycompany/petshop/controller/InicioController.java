package com.mycompany.petshop.controller;

import com.mycompany.petshop.dao.AnimalDAO;
import com.mycompany.petshop.dao.AtendimentoDAO;
import com.mycompany.petshop.dao.DashboardDAO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/** Tela inicial: agenda do dia, números da loja e aniversariantes do mês. */
@WebServlet(name = "InicioController", urlPatterns = "/inicio")
public class InicioController extends BaseController {

    private static final long serialVersionUID = 1L;

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final AtendimentoDAO atendimentoDAO = new AtendimentoDAO();
    private final AnimalDAO animalDAO = new AnimalDAO();

    @Override
    protected void tratarGet(String acao, HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        LocalDate hoje = LocalDate.now();
        req.setAttribute("hoje", hoje);
        req.setAttribute("resumo", dashboardDAO.carregarResumo());
        req.setAttribute("agenda", atendimentoDAO.listarDoDia(hoje));
        req.setAttribute("aniversariantes", animalDAO.listarAniversariantesDoMes());
        encaminhar(req, resp, "dashboard.jsp");
    }
}
