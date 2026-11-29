package com.mycompany.petshop.dao;

import com.mycompany.petshop.model.Animal;
import com.mycompany.petshop.model.Atendimento;
import com.mycompany.petshop.model.Cliente;
import com.mycompany.petshop.model.Pagamento;
import com.mycompany.petshop.model.enums.FormaPagamento;
import com.mycompany.petshop.model.enums.StatusAtendimento;
import com.mycompany.petshop.model.enums.StatusPagamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * O pagamento nasce junto com o atendimento (veja {@link AtendimentoDAO#inserir}) e é
 * removido junto com ele, por isso aqui só existem consulta e atualização.
 */
public class PagamentoDAO extends AbstractDAO {

    private static final String SELECT = "SELECT p.id_pagamento, p.valor, p.data_pagamento, p.forma_pagamento, "
            + "p.status, t.id_atendimento, t.data_atendimento, t.horario, t.status AS status_atendimento, "
            + "an.id_animal, an.nome AS nome_animal, c.id_cliente, c.nome AS nome_cliente "
            + "FROM pagamento p "
            + "JOIN atendimento t ON t.id_atendimento = p.id_atendimento "
            + "JOIN animal an ON an.id_animal = t.id_animal "
            + "JOIN cliente c ON c.id_cliente = an.id_cliente ";

    public Pagamento buscarPorId(int id) {
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(SELECT + "WHERE p.id_pagamento = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /** Pendentes primeiro (é o que a recepção precisa cobrar), depois os mais recentes. */
    public List<Pagamento> listarTodos() {
        String sql = SELECT + "ORDER BY CASE p.status WHEN 'PENDENTE' THEN 0 ELSE 1 END, "
                + "t.data_atendimento DESC, t.horario DESC";
        List<Pagamento> lista = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return lista;
    }

    /** Grava forma, status e data. As transições válidas são garantidas pela classe Pagamento. */
    public void atualizar(Pagamento p) {
        String sql = "UPDATE pagamento SET forma_pagamento = ?, status = ?, data_pagamento = ? WHERE id_pagamento = ?";
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getFormaPagamento().name());
            ps.setString(2, p.getStatus().name());
            ps.setObject(3, p.getDataPagamento());
            ps.setInt(4, p.getIdPagamento());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    private Pagamento mapear(ResultSet rs) throws SQLException {
        Cliente tutor = new Cliente();
        tutor.setIdCliente(rs.getInt("id_cliente"));
        tutor.setNome(rs.getString("nome_cliente"));
        Animal animal = new Animal();
        animal.setIdAnimal(rs.getInt("id_animal"));
        animal.setNome(rs.getString("nome_animal"));
        animal.setCliente(tutor);

        Atendimento atendimento = new Atendimento();
        atendimento.setIdAtendimento(rs.getInt("id_atendimento"));
        atendimento.setDataAtendimento(rs.getObject("data_atendimento", LocalDate.class));
        atendimento.setHorario(rs.getObject("horario", LocalTime.class));
        atendimento.setStatus(StatusAtendimento.valueOf(rs.getString("status_atendimento")));
        atendimento.setAnimal(animal);

        Pagamento p = new Pagamento();
        p.setIdPagamento(rs.getInt("id_pagamento"));
        p.setValor(rs.getBigDecimal("valor"));
        p.setDataPagamento(rs.getObject("data_pagamento", LocalDate.class));
        p.setFormaPagamento(FormaPagamento.valueOf(rs.getString("forma_pagamento")));
        p.setStatus(StatusPagamento.valueOf(rs.getString("status")));
        p.setAtendimento(atendimento);
        return p;
    }
}
