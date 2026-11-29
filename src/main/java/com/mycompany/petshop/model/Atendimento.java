package com.mycompany.petshop.model;

import com.mycompany.petshop.exception.RegraNegocioException;
import com.mycompany.petshop.model.enums.FormaPagamento;
import com.mycompany.petshop.model.enums.StatusAtendimento;
import com.mycompany.petshop.model.enums.StatusPagamento;
import com.mycompany.petshop.util.Validacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Atendimento de um animal (n:1 com Animal), com vários serviços (n:n) e um
 * pagamento (1:1). Concentra o processo de negócio automatizado:
 * o valor total é calculado a partir dos serviços e o pagamento pendente é gerado sozinho.
 */
public class Atendimento {

    public static final LocalTime ABERTURA = LocalTime.of(8, 0);
    public static final LocalTime FECHAMENTO = LocalTime.of(18, 0);

    private int idAtendimento;
    private LocalDate dataAtendimento;
    private LocalTime horario;
    private StatusAtendimento status = StatusAtendimento.AGENDADO;
    private BigDecimal valorTotal = BigDecimal.ZERO;
    private String observacoes;
    private Animal animal;
    private List<ItemAtendimento> itens = new ArrayList<>();
    private Pagamento pagamento;

    /** Inclui o serviço com o preço atual dele. Serviços repetidos são ignorados. */
    public void adicionarServico(Servico servico) {
        boolean jaIncluido = itens.stream()
                .anyMatch(i -> i.getServico().getIdServico() == servico.getIdServico());
        if (!jaIncluido) {
            itens.add(new ItemAtendimento(servico, servico.getValor()));
        }
    }

    /** Soma o valor dos itens e guarda o resultado em valorTotal. */
    public BigDecimal calcularValorTotal() {
        valorTotal = itens.stream()
                .map(ItemAtendimento::getValorUnitario)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return valorTotal;
    }

    public int getDuracaoTotalMinutos() {
        return itens.stream().mapToInt(i -> i.getServico().getDuracaoMinutos()).sum();
    }

    /** Cria o pagamento PENDENTE com o valor total atual (relação 1:1). */
    public Pagamento gerarPagamento(FormaPagamento forma) {
        Pagamento novo = new Pagamento();
        novo.setAtendimento(this);
        novo.setValor(valorTotal);
        novo.setFormaPagamento(forma);
        novo.setStatus(StatusPagamento.PENDENTE);
        this.pagamento = novo;
        return novo;
    }

    /** Muda o status respeitando as transições permitidas. */
    public void alterarStatus(StatusAtendimento novoStatus) {
        if (novoStatus == null || !status.podeIrPara(novoStatus)) {
            throw new RegraNegocioException("Não é possível mudar o atendimento de \"" + status.getDescricao()
                    + "\" para \"" + (novoStatus == null ? "?" : novoStatus.getDescricao()) + "\".");
        }
        status = novoStatus;
    }

    /** Só dá para editar enquanto está agendado e sem pagamento já aprovado. */
    public boolean podeEditar() {
        return status == StatusAtendimento.AGENDADO && (pagamento == null || pagamento.isPendente());
    }

    /** Atendimentos com pagamento aprovado não podem ser excluídos (há dinheiro registrado). */
    public boolean podeExcluir() {
        return pagamento == null || pagamento.getStatus() != StatusPagamento.APROVADO;
    }

    public void validar(boolean novo) {
        new Validacao()
                .erroSe(animal == null || animal.getIdAnimal() <= 0, "Selecione o animal.")
                .erroSe(dataAtendimento == null, "Data é obrigatória.")
                .erroSe(novo && dataAtendimento != null && dataAtendimento.isBefore(LocalDate.now()),
                        "A data do atendimento não pode estar no passado.")
                .erroSe(horario == null, "Horário é obrigatório.")
                .erroSe(horario != null && (horario.isBefore(ABERTURA) || horario.isAfter(FECHAMENTO)),
                        "O horário deve estar entre 08:00 e 18:00 (funcionamento da loja).")
                .erroSe(itens.isEmpty(), "Selecione ao menos um serviço.")
                .opcional(observacoes, "Observações", 1000)
                .erroSe(pagamento == null || pagamento.getFormaPagamento() == null, "Selecione a forma de pagamento.")
                .lancarSeHouverErros();
    }

    public boolean isNovo() { return idAtendimento == 0; }

    public List<StatusAtendimento> getProximosStatus() { return status.getProximos(); }

    public int getIdAtendimento() { return idAtendimento; }
    public void setIdAtendimento(int idAtendimento) { this.idAtendimento = idAtendimento; }
    public LocalDate getDataAtendimento() { return dataAtendimento; }
    public void setDataAtendimento(LocalDate dataAtendimento) { this.dataAtendimento = dataAtendimento; }
    public LocalTime getHorario() { return horario; }
    public void setHorario(LocalTime horario) { this.horario = horario; }
    public StatusAtendimento getStatus() { return status; }
    public void setStatus(StatusAtendimento status) { this.status = status; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal valorTotal) { this.valorTotal = valorTotal; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public Animal getAnimal() { return animal; }
    public void setAnimal(Animal animal) { this.animal = animal; }
    public List<ItemAtendimento> getItens() { return itens; }
    public void setItens(List<ItemAtendimento> itens) { this.itens = itens; }
    public Pagamento getPagamento() { return pagamento; }
    public void setPagamento(Pagamento pagamento) { this.pagamento = pagamento; }
}
