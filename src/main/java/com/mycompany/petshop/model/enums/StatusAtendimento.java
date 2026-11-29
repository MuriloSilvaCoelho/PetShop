package com.mycompany.petshop.model.enums;

import java.util.List;

/** Ciclo de vida de um atendimento. As transições permitidas ficam aqui, num só lugar. */
public enum StatusAtendimento {
    AGENDADO("Agendado", "Reagendar"),
    EM_ANDAMENTO("Em andamento", "Iniciar atendimento"),
    CONCLUIDO("Concluído", "Concluir atendimento"),
    CANCELADO("Cancelado", "Cancelar atendimento");

    private final String descricao;
    private final String rotuloAcao;

    StatusAtendimento(String descricao, String rotuloAcao) {
        this.descricao = descricao;
        this.rotuloAcao = rotuloAcao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Texto do botão que leva a este status (ex.: "Iniciar atendimento"). */
    public String getRotuloAcao() {
        return rotuloAcao;
    }

    public boolean podeIrPara(StatusAtendimento destino) {
        return switch (this) {
            case AGENDADO -> destino == EM_ANDAMENTO || destino == CANCELADO;
            case EM_ANDAMENTO -> destino == CONCLUIDO || destino == CANCELADO;
            default -> false;
        };
    }

    /** Status para os quais este pode avançar (usado para montar os botões da tela). */
    public List<StatusAtendimento> getProximos() {
        return List.of(values()).stream().filter(this::podeIrPara).toList();
    }
}
