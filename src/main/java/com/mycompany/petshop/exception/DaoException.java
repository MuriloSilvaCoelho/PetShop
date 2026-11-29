package com.mycompany.petshop.exception;

/**
 * Falha técnica de acesso ao banco (conexão, SQL inválido, etc.).
 * Os detalhes vão para o log do servidor; o usuário vê apenas uma mensagem genérica.
 */
public class DaoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public DaoException(String mensagem) {
        super(mensagem);
    }
}
