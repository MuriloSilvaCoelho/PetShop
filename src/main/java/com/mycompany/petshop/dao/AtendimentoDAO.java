package com.mycompany.petshop.dao;

import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.model.Animal;
import com.mycompany.petshop.model.Atendimento;
import com.mycompany.petshop.model.Cliente;
import com.mycompany.petshop.model.ItemAtendimento;
import com.mycompany.petshop.model.Pagamento;
import com.mycompany.petshop.model.Servico;
import com.mycompany.petshop.model.enums.FormaPagamento;
import com.mycompany.petshop.model.enums.StatusAtendimento;
import com.mycompany.petshop.model.enums.StatusPagamento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Persiste o atendimento junto com seus itens (n:n com serviço) e seu pagamento (1:1).
 * Toda gravação que mexe em mais de uma tabela roda em transação.
 */
public class AtendimentoDAO extends AbstractDAO implements CrudDAO<Atendimento> {

    private static final String SELECT = "SELECT t.id_atendimento, t.data_atendimento, t.horario, t.status, "
            + "t.valor_total, t.observacoes, an.id_animal, an.nome AS nome_animal, an.especie, "
            + "c.id_cliente, c.nome AS nome_cliente, "
            + "p.id_pagamento, p.valor AS valor_pagamento, p.data_pagamento, p.forma_pagamento, "
            + "p.status AS status_pagamento "
            + "FROM atendimento t "
            + "JOIN animal an ON an.id_animal = t.id_animal "
            + "JOIN cliente c ON c.id_cliente = an.id_cliente "
            + "LEFT JOIN pagamento p ON p.id_atendimento = t.id_atendimento ";

    private static final String ORDEM_RECENTES = "ORDER BY t.data_atendimento DESC, t.horario DESC";

    /** Grava atendimento + itens + pagamento pendente de uma só vez. */
    @Override
    public void inserir(Atendimento a) {
        emTransacao(con -> {
            String sql = "INSERT INTO atendimento (data_atendimento, horario, status, valor_total, observacoes, id_animal) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setObject(1, a.getDataAtendimento());
                ps.setObject(2, a.getHorario());
                ps.setString(3, a.getStatus().name());
                ps.setBigDecimal(4, a.getValorTotal());
                ps.setString(5, a.getObservacoes());
                ps.setInt(6, a.getAnimal().getIdAnimal());
                ps.executeUpdate();
                try (ResultSet chaves = ps.getGeneratedKeys()) {
                    if (chaves.next()) {
                        a.setIdAtendimento(chaves.getInt(1));
                    }
                }
            }
            gravarItens(con, a);
            gravarPagamento(con, a);
        });
    }

    /**
     * Atualiza um atendimento ainda agendado: troca os itens e acompanha o valor/forma do
     * pagamento enquanto ele estiver pendente.
     */
    @Override
    public void atualizar(Atendimento a) {
        emTransacao(con -> {
            String sql = "UPDATE atendimento SET data_atendimento = ?, horario = ?, valor_total = ?, "
                    + "observacoes = ?, id_animal = ? WHERE id_atendimento = ? AND status = 'AGENDADO'";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setObject(1, a.getDataAtendimento());
                ps.setObject(2, a.getHorario());
                ps.setBigDecimal(3, a.getValorTotal());
                ps.setString(4, a.getObservacoes());
                ps.setInt(5, a.getAnimal().getIdAnimal());
                ps.setInt(6, a.getIdAtendimento());
                if (ps.executeUpdate() == 0) {
                    throw new RegraNegocioException("Atendimento não encontrado ou não está mais agendado.");
                }
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM atendimento_servico WHERE id_atendimento = ?")) {
                ps.setInt(1, a.getIdAtendimento());
                ps.executeUpdate();
            }
            gravarItens(con, a);
            String sqlPagamento = "UPDATE pagamento SET valor = ?, forma_pagamento = ? "
                    + "WHERE id_atendimento = ? AND status = 'PENDENTE'";
            try (PreparedStatement ps = con.prepareStatement(sqlPagamento)) {
                ps.setBigDecimal(1, a.getPagamento().getValor());
                ps.setString(2, a.getPagamento().getFormaPagamento().name());
                ps.setInt(3, a.getIdAtendimento());
                ps.executeUpdate();
            }
        });
    }

    /** Muda o status. Ao cancelar o atendimento, o pagamento pendente é cancelado junto. */
    public void atualizarStatus(int idAtendimento, StatusAtendimento novoStatus) {
        emTransacao(con -> {
            try (PreparedStatement ps = con.prepareStatement("UPDATE atendimento SET status = ? WHERE id_atendimento = ?")) {
                ps.setString(1, novoStatus.name());
                ps.setInt(2, idAtendimento);
                ps.executeUpdate();
            }
            if (novoStatus == StatusAtendimento.CANCELADO) {
                String sql = "UPDATE pagamento SET status = 'CANCELADO' WHERE id_atendimento = ? AND status = 'PENDENTE'";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idAtendimento);
                    ps.executeUpdate();
                }
            }
        });
    }

    /** Itens e pagamento são removidos em cascata pelo banco (ON DELETE CASCADE). */
    @Override
    public void excluir(int id) {
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM atendimento WHERE id_atendimento = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /** Busca completa: inclui os itens (serviços) e o pagamento. */
    @Override
    public Atendimento buscarPorId(int id) {
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE t.id_atendimento = ?")) {
            ps.setInt(1, id);
            Atendimento a;
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                a = mapear(rs);
            }
            a.setItens(carregarItens(con, id));
            return a;
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    @Override
    public List<Atendimento> listarTodos() {
        return consultar(SELECT + ORDEM_RECENTES);
    }

    public List<Atendimento> listarPorAnimal(int idAnimal) {
        return consultar(SELECT + "WHERE t.id_animal = ? " + ORDEM_RECENTES, idAnimal);
    }

    /** Agenda de um dia, em ordem de horário (usada na tela inicial). */
    public List<Atendimento> listarDoDia(LocalDate dia) {
        return consultar(SELECT + "WHERE t.data_atendimento = ? ORDER BY t.horario", dia);
    }

    private List<Atendimento> consultar(String sql, Object... parametros) {
        List<Atendimento> lista = new ArrayList<>();
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return lista;
    }

    private void gravarItens(Connection con, Atendimento a) throws SQLException {
        String sql = "INSERT INTO atendimento_servico (id_atendimento, id_servico, valor_unitario) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (ItemAtendimento item : a.getItens()) {
                ps.setInt(1, a.getIdAtendimento());
                ps.setInt(2, item.getServico().getIdServico());
                ps.setBigDecimal(3, item.getValorUnitario());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void gravarPagamento(Connection con, Atendimento a) throws SQLException {
        Pagamento p = a.getPagamento();
        String sql = "INSERT INTO pagamento (id_atendimento, valor, data_pagamento, forma_pagamento, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getIdAtendimento());
            ps.setBigDecimal(2, p.getValor());
            ps.setObject(3, p.getDataPagamento());
            ps.setString(4, p.getFormaPagamento().name());
            ps.setString(5, p.getStatus().name());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    p.setIdPagamento(chaves.getInt(1));
                }
            }
        }
    }

    private List<ItemAtendimento> carregarItens(Connection con, int idAtendimento) throws SQLException {
        String sql = "SELECT s.id_servico, s.nome, s.descricao, s.categoria, s.valor, s.duracao_minutos, s.ativo, "
                + "i.valor_unitario FROM atendimento_servico i JOIN servico s ON s.id_servico = i.id_servico "
                + "WHERE i.id_atendimento = ? ORDER BY s.nome";
        List<ItemAtendimento> itens = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAtendimento);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Servico s = new Servico();
                    s.setIdServico(rs.getInt("id_servico"));
                    s.setNome(rs.getString("nome"));
                    s.setDescricao(rs.getString("descricao"));
                    s.setCategoria(rs.getString("categoria"));
                    s.setValor(rs.getBigDecimal("valor"));
                    s.setDuracaoMinutos(rs.getInt("duracao_minutos"));
                    s.setAtivo(rs.getBoolean("ativo"));
                    itens.add(new ItemAtendimento(s, rs.getBigDecimal("valor_unitario")));
                }
            }
        }
        return itens;
    }

    private Atendimento mapear(ResultSet rs) throws SQLException {
        Atendimento a = new Atendimento();
        a.setIdAtendimento(rs.getInt("id_atendimento"));
        a.setDataAtendimento(rs.getObject("data_atendimento", LocalDate.class));
        a.setHorario(rs.getObject("horario", LocalTime.class));
        a.setStatus(StatusAtendimento.valueOf(rs.getString("status")));
        a.setValorTotal(rs.getBigDecimal("valor_total"));
        a.setObservacoes(rs.getString("observacoes"));

        Cliente tutor = new Cliente();
        tutor.setIdCliente(rs.getInt("id_cliente"));
        tutor.setNome(rs.getString("nome_cliente"));
        Animal animal = new Animal();
        animal.setIdAnimal(rs.getInt("id_animal"));
        animal.setNome(rs.getString("nome_animal"));
        animal.setEspecie(rs.getString("especie"));
        animal.setCliente(tutor);
        a.setAnimal(animal);

        int idPagamento = rs.getInt("id_pagamento");
        if (!rs.wasNull()) {
            Pagamento p = new Pagamento();
            p.setIdPagamento(idPagamento);
            p.setValor(rs.getBigDecimal("valor_pagamento"));
            p.setDataPagamento(rs.getObject("data_pagamento", LocalDate.class));
            p.setFormaPagamento(FormaPagamento.valueOf(rs.getString("forma_pagamento")));
            p.setStatus(StatusPagamento.valueOf(rs.getString("status_pagamento")));
            a.setPagamento(p);
        }
        return a;
    }
}
