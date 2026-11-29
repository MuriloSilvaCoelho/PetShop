package com.mycompany.petshop.dao;

import com.mycompany.petshop.model.Animal;
import com.mycompany.petshop.model.Cliente;
import com.mycompany.petshop.model.enums.Porte;
import com.mycompany.petshop.model.enums.Sexo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AnimalDAO extends AbstractDAO implements CrudDAO<Animal> {

    /** Já traz o nome do tutor para as telas não precisarem de uma segunda consulta. */
    private static final String SELECT = "SELECT a.id_animal, a.nome, a.especie, a.raca, a.sexo, "
            + "a.data_nascimento, a.peso, a.cor, a.porte, a.observacoes, a.alergias, a.id_cliente, "
            + "c.nome AS nome_cliente FROM animal a JOIN cliente c ON c.id_cliente = a.id_cliente ";

    private static final String MSG_VINCULO = "Não é possível excluir o animal: ele possui atendimentos registrados.";

    @Override
    public void inserir(Animal a) {
        String sql = "INSERT INTO animal (nome, especie, raca, sexo, data_nascimento, peso, cor, porte, "
                + "observacoes, alergias, id_cliente) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, a);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    a.setIdAnimal(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw traduzir(e, "Já existe um animal com estes dados.", MSG_VINCULO);
        }
    }

    @Override
    public void atualizar(Animal a) {
        String sql = "UPDATE animal SET nome = ?, especie = ?, raca = ?, sexo = ?, data_nascimento = ?, "
                + "peso = ?, cor = ?, porte = ?, observacoes = ?, alergias = ?, id_cliente = ? WHERE id_animal = ?";
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, a);
            ps.setInt(12, a.getIdAnimal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e, "Já existe um animal com estes dados.", MSG_VINCULO);
        }
    }

    @Override
    public void excluir(int id) {
        try (Connection con = abrir();
             PreparedStatement ps = con.prepareStatement("DELETE FROM animal WHERE id_animal = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduzir(e, "Registro duplicado.", MSG_VINCULO);
        }
    }

    @Override
    public Animal buscarPorId(int id) {
        try (Connection con = abrir(); PreparedStatement ps = con.prepareStatement(SELECT + "WHERE a.id_animal = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    @Override
    public List<Animal> listarTodos() {
        return consultar(SELECT + "ORDER BY a.nome");
    }

    public List<Animal> listarPorCliente(int idCliente) {
        return consultar(SELECT + "WHERE a.id_cliente = ? ORDER BY a.nome", idCliente);
    }

    /** Animais que fazem aniversário neste mês, em ordem de dia. */
    public List<Animal> listarAniversariantesDoMes() {
        return consultar(SELECT + "WHERE a.data_nascimento IS NOT NULL "
                + "AND MONTH(a.data_nascimento) = MONTH(CURDATE()) ORDER BY DAY(a.data_nascimento), a.nome");
    }

    private List<Animal> consultar(String sql, Object... parametros) {
        List<Animal> lista = new ArrayList<>();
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

    private void preencher(PreparedStatement ps, Animal a) throws SQLException {
        ps.setString(1, a.getNome());
        ps.setString(2, a.getEspecie());
        ps.setString(3, a.getRaca());
        ps.setString(4, a.getSexo().name());
        ps.setObject(5, a.getDataNascimento());
        ps.setBigDecimal(6, a.getPeso());
        ps.setString(7, a.getCor());
        ps.setString(8, a.getPorte().name());
        ps.setString(9, a.getObservacoes());
        ps.setString(10, a.getAlergias());
        ps.setInt(11, a.getCliente().getIdCliente());
    }

    private Animal mapear(ResultSet rs) throws SQLException {
        Animal a = new Animal();
        a.setIdAnimal(rs.getInt("id_animal"));
        a.setNome(rs.getString("nome"));
        a.setEspecie(rs.getString("especie"));
        a.setRaca(rs.getString("raca"));
        a.setSexo(Sexo.valueOf(rs.getString("sexo")));
        a.setDataNascimento(rs.getObject("data_nascimento", LocalDate.class));
        a.setPeso(rs.getBigDecimal("peso"));
        a.setCor(rs.getString("cor"));
        a.setPorte(Porte.valueOf(rs.getString("porte")));
        a.setObservacoes(rs.getString("observacoes"));
        a.setAlergias(rs.getString("alergias"));
        Cliente tutor = new Cliente();
        tutor.setIdCliente(rs.getInt("id_cliente"));
        tutor.setNome(rs.getString("nome_cliente"));
        a.setCliente(tutor);
        return a;
    }
}
