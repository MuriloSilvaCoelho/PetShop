package com.mycompany.petshop.model;

import com.mycompany.petshop.model.enums.Porte;
import com.mycompany.petshop.model.enums.Sexo;
import com.mycompany.petshop.util.Validacao;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Animal atendido pela loja. Pertence a um {@link Cliente} (n:1). */
public class Animal {

    private static final BigDecimal PESO_MAXIMO = new BigDecimal("200");

    private int idAnimal;
    private String nome;
    private String especie;
    private String raca;
    private Sexo sexo;
    private LocalDate dataNascimento;
    private BigDecimal peso;
    private String cor;
    private Porte porte;
    private String observacoes;
    private String alergias;
    private Cliente cliente;

    public void validar() {
        new Validacao()
                .obrigatorio(nome, "Nome", 80)
                .obrigatorio(especie, "Espécie", 40)
                .opcional(raca, "Raça", 60)
                .erroSe(sexo == null, "Sexo é obrigatório.")
                .erroSe(porte == null, "Porte é obrigatório.")
                .erroSe(peso == null || peso.signum() <= 0, "Peso deve ser maior que zero.")
                .erroSe(peso != null && peso.compareTo(PESO_MAXIMO) > 0, "Peso deve ser de no máximo 200 kg.")
                .erroSe(dataNascimento != null && dataNascimento.isAfter(LocalDate.now()), "Data de nascimento não pode estar no futuro.")
                .opcional(cor, "Cor", 40)
                .opcional(alergias, "Alergias", 255)
                .opcional(observacoes, "Observações", 1000)
                .erroSe(cliente == null || cliente.getIdCliente() <= 0, "Selecione o tutor do animal.")
                .lancarSeHouverErros();
    }

    public boolean isNovo() { return idAnimal == 0; }

    public int getIdAnimal() { return idAnimal; }
    public void setIdAnimal(int idAnimal) { this.idAnimal = idAnimal; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }
    public String getRaca() { return raca; }
    public void setRaca(String raca) { this.raca = raca; }
    public Sexo getSexo() { return sexo; }
    public void setSexo(Sexo sexo) { this.sexo = sexo; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public BigDecimal getPeso() { return peso; }
    public void setPeso(BigDecimal peso) { this.peso = peso; }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
    public Porte getPorte() { return porte; }
    public void setPorte(Porte porte) { this.porte = porte; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
