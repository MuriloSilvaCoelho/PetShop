package com.mycompany.petshop.model;

import java.math.BigDecimal;

/**
 * Item de um atendimento (relação n:n entre Atendimento e Servico).
 * Guarda o valor cobrado na época, porque o preço do serviço pode mudar depois.
 */
public class ItemAtendimento {

    private final Servico servico;
    private final BigDecimal valorUnitario;

    public ItemAtendimento(Servico servico, BigDecimal valorUnitario) {
        this.servico = servico;
        this.valorUnitario = valorUnitario;
    }

    public Servico getServico() { return servico; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
}
