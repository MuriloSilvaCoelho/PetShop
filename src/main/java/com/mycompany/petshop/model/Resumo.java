package com.mycompany.petshop.model;

import java.math.BigDecimal;

/** Números da tela inicial. */
public class Resumo {

    private int totalClientes;
    private int totalAnimais;
    private int atendimentosHoje;
    private int agendados;
    private BigDecimal valorAReceber = BigDecimal.ZERO;
    private BigDecimal recebidoNoMes = BigDecimal.ZERO;

    public int getTotalClientes() { return totalClientes; }
    public void setTotalClientes(int totalClientes) { this.totalClientes = totalClientes; }
    public int getTotalAnimais() { return totalAnimais; }
    public void setTotalAnimais(int totalAnimais) { this.totalAnimais = totalAnimais; }
    public int getAtendimentosHoje() { return atendimentosHoje; }
    public void setAtendimentosHoje(int atendimentosHoje) { this.atendimentosHoje = atendimentosHoje; }
    public int getAgendados() { return agendados; }
    public void setAgendados(int agendados) { this.agendados = agendados; }
    public BigDecimal getValorAReceber() { return valorAReceber; }
    public void setValorAReceber(BigDecimal valorAReceber) { this.valorAReceber = valorAReceber; }
    public BigDecimal getRecebidoNoMes() { return recebidoNoMes; }
    public void setRecebidoNoMes(BigDecimal recebidoNoMes) { this.recebidoNoMes = recebidoNoMes; }
}
