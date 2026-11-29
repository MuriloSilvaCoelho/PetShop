package com.mycompany.petshop.model;

import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.model.enums.FormaPagamento;
import com.mycompany.petshop.model.enums.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Pagamento de um atendimento (relação 1:1). Nasce PENDENTE junto com o atendimento. */
public class Pagamento {

    private int idPagamento;
    private BigDecimal valor = BigDecimal.ZERO;
    private LocalDate dataPagamento;
    private FormaPagamento formaPagamento;
    private StatusPagamento status = StatusPagamento.PENDENTE;
    private Atendimento atendimento;

    public boolean isPendente() {
        return status == StatusPagamento.PENDENTE;
    }

    public void confirmar() {
        exigirPendente("confirmado");
        status = StatusPagamento.APROVADO;
        dataPagamento = LocalDate.now();
    }

    public void cancelar() {
        exigirPendente("cancelado");
        status = StatusPagamento.CANCELADO;
    }

    public void alterarForma(FormaPagamento nova) {
        exigirPendente("alterado");
        if (nova == null) {
            throw new RegraNegocioException("Selecione a forma de pagamento.");
        }
        formaPagamento = nova;
    }

    private void exigirPendente(String acao) {
        if (!isPendente()) {
            throw new RegraNegocioException("Só é possível alterar pagamentos pendentes. Este pagamento já está "
                    + status.getDescricao().toLowerCase() + " e não pode ser " + acao + ".");
        }
    }

    public int getIdPagamento() { return idPagamento; }
    public void setIdPagamento(int idPagamento) { this.idPagamento = idPagamento; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public void setDataPagamento(LocalDate dataPagamento) { this.dataPagamento = dataPagamento; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
    public StatusPagamento getStatus() { return status; }
    public void setStatus(StatusPagamento status) { this.status = status; }
    public Atendimento getAtendimento() { return atendimento; }
    public void setAtendimento(Atendimento atendimento) { this.atendimento = atendimento; }
}
