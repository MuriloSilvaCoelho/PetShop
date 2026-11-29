package com.mycompany.petshop.model;

import com.mycompany.petshop.util.Validacao;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Serviço oferecido pela loja (banho, tosa, consulta...). */
public class Servico {

    private static final BigDecimal VALOR_MAXIMO = new BigDecimal("99999.99");

    private int idServico;
    private String nome;
    private String descricao;
    private String categoria;
    private BigDecimal valor;
    private int duracaoMinutos;
    private boolean ativo = true;
    private LocalDate dataCadastro;

    public void validar() {
        new Validacao()
                .obrigatorio(nome, "Nome", 80)
                .obrigatorio(categoria, "Categoria", 40)
                .opcional(descricao, "Descrição", 255)
                .erroSe(valor == null || valor.signum() < 0, "Valor não pode ser negativo.")
                .erroSe(valor != null && valor.compareTo(VALOR_MAXIMO) > 0, "Valor máximo permitido: 99.999,99.")
                .erroSe(duracaoMinutos < 1 || duracaoMinutos > 600, "Duração deve ficar entre 1 e 600 minutos.")
                .lancarSeHouverErros();
    }

    public boolean isNovo() { return idServico == 0; }

    public int getIdServico() { return idServico; }
    public void setIdServico(int idServico) { this.idServico = idServico; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public int getDuracaoMinutos() { return duracaoMinutos; }
    public void setDuracaoMinutos(int duracaoMinutos) { this.duracaoMinutos = duracaoMinutos; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public LocalDate getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDate dataCadastro) { this.dataCadastro = dataCadastro; }
}
