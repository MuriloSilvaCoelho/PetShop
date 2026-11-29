package com.mycompany.petshop.dao;

import com.mycompany.petshop.model.Servico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class ServicoDAO extends AbstractDAO implements CrudDAO<Servico> {

    private static final String COLUNAS = "id_servico, nome, descricao, categoria, valor, duracao_minutos, ativo, data_cadastro";

    private static final String MSG_VINCULO =
            "Não é possível excluir: este serviço já foi usado em atendimentos. Desative-o para que não seja mais oferecido.";

    @Override
    public void inserir(Servico s) {
        String sql = "INSERT INTO servico (nome, descricao, categoria, valor, duracao_minutos, ativo, data_cadastro) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherDadosEditaveis(ps, s);
            ps.setObject(7, s.getDataCadastro());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    s.setIdServico(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw traduzir(e, "Já existe um serviço com estes dados.", MSG_VINCULO);
        }
    }

    @Override
    public void atualizar(Servico s) {
        String sql = "UPDATE servico SET nome = ?, descricao = ?, categoria = ?, valor = ?, "
                + "duracao_minutos = ?, ativo = ? WHERE id_servico = ?";
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencherDadosEditaveis(ps, s);
            ps.setInt(7, s.getIdServico());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e, "Já existe um serviço com estes dados.", MSG_VINCULO);
        }
    }

    @Override
    public void excluir(int id) {
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM servico WHERE id_servico = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e, "Registro duplicado.", MSG_VINCULO);
        }
    }

    @Override
    public Servico buscarPorId(int id) {
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM servico WHERE id_servico = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    @Override
    public List<Servico> listarTodos() {
        return consultar("SELECT " + COLUNAS + " FROM servico ORDER BY categoria, nome");
    }

    public List<Servico> listarAtivos() {
        return consultar("SELECT " + COLUNAS + " FROM servico WHERE ativo = 1 ORDER BY categoria, nome");
    }

    /** Busca vários serviços de uma vez (usado ao montar um atendimento). */
    public List<Servico> buscarPorIds(Collection<Integer> ids) {
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        String marcadores = String.join(", ", Collections.nCopies(ids.size(), "?"));
        return consultar("SELECT " + COLUNAS + " FROM servico WHERE id_servico IN (" + marcadores + ") ORDER BY nome",
                ids.toArray());
    }

    public void alterarAtivo(int id, boolean ativo) {
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement("UPDATE servico SET ativo = ? WHERE id_servico = ?")) {
            ps.setBoolean(1, ativo);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    private List<Servico> consultar(String sql, Object... parametros) {
        List<Servico> lista = new ArrayList<>();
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

    private void preencherDadosEditaveis(PreparedStatement ps, Servico s) throws SQLException {
        ps.setString(1, s.getNome());
        ps.setString(2, s.getDescricao());
        ps.setString(3, s.getCategoria());
        ps.setBigDecimal(4, s.getValor());
        ps.setInt(5, s.getDuracaoMinutos());
        ps.setBoolean(6, s.isAtivo());
    }

    private Servico mapear(ResultSet rs) throws SQLException {
        Servico s = new Servico();
        s.setIdServico(rs.getInt("id_servico"));
        s.setNome(rs.getString("nome"));
        s.setDescricao(rs.getString("descricao"));
        s.setCategoria(rs.getString("categoria"));
        s.setValor(rs.getBigDecimal("valor"));
        s.setDuracaoMinutos(rs.getInt("duracao_minutos"));
        s.setAtivo(rs.getBoolean("ativo"));
        s.setDataCadastro(rs.getObject("data_cadastro", LocalDate.class));
        return s;
    }
}
