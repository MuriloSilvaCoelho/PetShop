package com.mycompany.petshop.dao;

import com.mycompany.petshop.model.Resumo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Consulta agregada que alimenta a tela inicial. */
public class DashboardDAO extends AbstractDAO {

    public Resumo carregarResumo() {
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM cliente) AS total_clientes, "
                + "(SELECT COUNT(*) FROM animal) AS total_animais, "
                + "(SELECT COUNT(*) FROM atendimento WHERE data_atendimento = CURDATE() AND status <> 'CANCELADO') AS hoje, "
                + "(SELECT COUNT(*) FROM atendimento WHERE status = 'AGENDADO' AND data_atendimento >= CURDATE()) AS agendados, "
                + "(SELECT COALESCE(SUM(valor), 0) FROM pagamento WHERE status = 'PENDENTE') AS a_receber, "
                + "(SELECT COALESCE(SUM(valor), 0) FROM pagamento WHERE status = 'APROVADO' "
                + "   AND YEAR(data_pagamento) = YEAR(CURDATE()) AND MONTH(data_pagamento) = MONTH(CURDATE())) AS recebido_mes";
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            Resumo r = new Resumo();
            if (rs.next()) {
                r.setTotalClientes(rs.getInt("total_clientes"));
                r.setTotalAnimais(rs.getInt("total_animais"));
                r.setAtendimentosHoje(rs.getInt("hoje"));
                r.setAgendados(rs.getInt("agendados"));
                r.setValorAReceber(rs.getBigDecimal("a_receber"));
                r.setRecebidoNoMes(rs.getBigDecimal("recebido_mes"));
            }
            return r;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }
}
