package com.mycompany.petshop.dao;

import com.mycompany.petshop.exception.DaoException;
import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.util.Conexao;

import java.sql.Connection;
import java.sql.SQLException;

/** Infraestrutura compartilhada pelos DAOs: conexão, transação e tradução de erros do MySQL. */
abstract class AbstractDAO {

    /** Trecho de código que roda dentro de uma transação. */
    @FunctionalInterface
    protected interface Operacao {
        void executar(Connection con) throws SQLException;
    }

    protected Connection abrir() {
        return Conexao.getConexao();
    }

    /** Executa várias instruções como uma unidade: ou tudo é gravado, ou nada. */
    protected void emTransacao(Operacao operacao) {
        try (Connection con = abrir()) {
            con.setAutoCommit(false);
            try {
                operacao.executar(con);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    protected RuntimeException traduzir(SQLException e) {
        return traduzir(e, "Já existe um registro com estes dados.",
                "Não é possível excluir: existem registros vinculados a este item.");
    }

    /**
     * Converte erros conhecidos do MySQL em mensagens amigáveis.
     * 1062 = valor duplicado; 1451 = existem filhos vinculados; 1452 = referência inexistente.
     */
    protected RuntimeException traduzir(SQLException e, String mensagemDuplicado, String mensagemVinculo) {
        switch (e.getErrorCode()) {
            case 1062:
                return new RegraNegocioException(mensagemDuplicado);
            case 1451:
                return new RegraNegocioException(mensagemVinculo);
            case 1452:
                return new RegraNegocioException("O registro relacionado informado não existe.");
            default:
                return new DaoException("Erro ao acessar o banco de dados (código " + e.getErrorCode() + ").", e);
        }
    }
}
