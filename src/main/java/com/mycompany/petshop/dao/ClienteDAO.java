package com.mycompany.petshop.dao;

import com.mycompany.petshop.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO extends AbstractDAO implements CrudDAO<Cliente> {

    private static final String COLUNAS = "id_cliente, nome, cpf, telefone, email, data_nascimento, "
            + "endereco, numero, bairro, cidade, cep, data_cadastro";

    private static final String MSG_CPF_DUPLICADO = "Já existe um cliente cadastrado com este CPF.";
    private static final String MSG_VINCULO = "Não é possível excluir o cliente: ele ainda possui animais cadastrados.";

    @Override
    public void inserir(Cliente c) {
        String sql = "INSERT INTO cliente (nome, cpf, telefone, email, data_nascimento, endereco, numero, "
                + "bairro, cidade, cep, data_cadastro) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencherDadosEditaveis(ps, c);
            ps.setObject(11, c.getDataCadastro());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    c.setIdCliente(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw traduzir(e, MSG_CPF_DUPLICADO, MSG_VINCULO);
        }
    }

    /** Não altera data_cadastro: ela é gravada uma única vez, na inserção. */
    @Override
    public void atualizar(Cliente c) {
        String sql = "UPDATE cliente SET nome = ?, cpf = ?, telefone = ?, email = ?, data_nascimento = ?, "
                + "endereco = ?, numero = ?, bairro = ?, cidade = ?, cep = ? WHERE id_cliente = ?";
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencherDadosEditaveis(ps, c);
            ps.setInt(11, c.getIdCliente());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e, MSG_CPF_DUPLICADO, MSG_VINCULO);
        }
    }

    @Override
    public void excluir(int id) {
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM cliente WHERE id_cliente = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e, MSG_CPF_DUPLICADO, MSG_VINCULO);
        }
    }

    @Override
    public Cliente buscarPorId(int id) {
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM cliente WHERE id_cliente = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement("SELECT " + COLUNAS + " FROM cliente ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
        return lista;
    }

    private void preencherDadosEditaveis(PreparedStatement ps, Cliente c) throws SQLException {
        ps.setString(1, c.getNome());
        ps.setString(2, c.getCpf());
        ps.setString(3, c.getTelefone());
        ps.setString(4, c.getEmail());
        ps.setObject(5, c.getDataNascimento());
        ps.setString(6, c.getEndereco());
        ps.setString(7, c.getNumero());
        ps.setString(8, c.getBairro());
        ps.setString(9, c.getCidade());
        ps.setString(10, c.getCep());
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNome(rs.getString("nome"));
        c.setCpf(rs.getString("cpf"));
        c.setTelefone(rs.getString("telefone"));
        c.setEmail(rs.getString("email"));
        c.setDataNascimento(rs.getObject("data_nascimento", LocalDate.class));
        c.setEndereco(rs.getString("endereco"));
        c.setNumero(rs.getString("numero"));
        c.setBairro(rs.getString("bairro"));
        c.setCidade(rs.getString("cidade"));
        c.setCep(rs.getString("cep"));
        c.setDataCadastro(rs.getObject("data_cadastro", LocalDate.class));
        return c;
    }
}
