package com.mycompany.petshop.util;

import com.mycompany.petshop.exception.RegraNegocioException;

import java.util.ArrayList;
import java.util.List;

/** Acumula erros de validação e lança uma única exceção com todos eles. */
public final class Validacao {

    private final List<String> erros = new ArrayList<>();

    public Validacao obrigatorio(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            erros.add(campo + " é obrigatório.");
        } else if (valor.length() > tamanhoMaximo) {
            erros.add(campo + " deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return this;
    }

    public Validacao opcional(String valor, String campo, int tamanhoMaximo) {
        if (valor != null && valor.length() > tamanhoMaximo) {
            erros.add(campo + " deve ter no máximo " + tamanhoMaximo + " caracteres.");
        }
        return this;
    }

    public Validacao erroSe(boolean condicao, String mensagem) {
        if (condicao) {
            erros.add(mensagem);
        }
        return this;
    }

    public void lancarSeHouverErros() {
        if (!erros.isEmpty()) {
            throw new RegraNegocioException(erros);
        }
    }
}
