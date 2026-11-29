package com.mycompany.petshop.exception;

import java.util.Collections;
import java.util.List;

/**
 * Violação de regra de negócio ou de validação. A mensagem é segura para ser
 * exibida ao usuário (nunca contém detalhes técnicos).
 */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final List<String> erros;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
        this.erros = Collections.singletonList(mensagem);
    }

    public RegraNegocioException(List<String> erros) {
        super(String.join(" ", erros));
        this.erros = List.copyOf(erros);
    }

    public List<String> getErros() {
        return erros;
    }
}
