package com.mycompany.petshop.util;

import com.mycompany.petshop.exception.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexões com o MySQL.
 * A configuração vem de db.properties e pode ser sobrescrita por variáveis de
 * ambiente (PETSHOP_DB_URL, PETSHOP_DB_USER, PETSHOP_DB_PASSWORD, PETSHOP_DB_DRIVER),
 * evitando senhas fixas no código.
 */
public final class Conexao {

    private static final Properties CONFIG = carregarConfiguracao();

    private Conexao() {
    }

    private static Properties carregarConfiguracao() {
        Properties props = new Properties();
        try (InputStream in = Conexao.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new DaoException("Não foi possível ler o arquivo db.properties.", e);
        }
        return props;
    }

    private static String valor(String chave, String variavelAmbiente, String padrao) {
        String doAmbiente = System.getenv(variavelAmbiente);
        if (doAmbiente != null && !doAmbiente.isBlank()) {
            return doAmbiente;
        }
        return CONFIG.getProperty(chave, padrao);
    }

    /** Abre uma nova conexão. Quem chamar deve fechá-la (use try-with-resources). */
    public static Connection getConexao() {
        try {
            Class.forName(valor("db.driver", "PETSHOP_DB_DRIVER", "com.mysql.cj.jdbc.Driver"));
            return DriverManager.getConnection(
                    valor("db.url", "PETSHOP_DB_URL", "jdbc:mysql://localhost:3306/petshop"),
                    valor("db.user", "PETSHOP_DB_USER", "root"),
                    valor("db.password", "PETSHOP_DB_PASSWORD", ""));
        } catch (ClassNotFoundException e) {
            throw new DaoException("Driver JDBC não encontrado. Verifique a dependência mysql-connector-j no pom.xml.", e);
        } catch (SQLException e) {
            throw new DaoException("Não foi possível conectar ao banco de dados. Verifique db.properties e se o MySQL está ligado.", e);
        }
    }
}
