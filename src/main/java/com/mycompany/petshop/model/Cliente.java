package com.mycompany.petshop.model;

import com.mycompany.petshop.util.Validacao;
import com.mycompany.petshop.util.Validador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tutor dos animais. Relação 1:n com {@link Animal}. */
public class Cliente {

    private int idCliente;
    private String nome;
    private String cpf;
    private String telefone;
    private String email;
    private LocalDate dataNascimento;
    private String endereco;
    private String numero;
    private String bairro;
    private String cidade;
    private String cep;
    private LocalDate dataCadastro;
    private List<Animal> animais = new ArrayList<>();

    /** Valida os dados e lança RegraNegocioException com todos os problemas encontrados. */
    public void validar() {
        new Validacao()
                .obrigatorio(nome, "Nome", 120)
                .erroSe(nome != null && !nome.isBlank() && nome.length() < 3, "Nome deve ter pelo menos 3 caracteres.")
                .erroSe(!Validador.cpfValido(cpf), "CPF inválido.")
                .erroSe(telefone != null && !telefone.matches("\\d{10,11}"), "Telefone deve ter 10 ou 11 dígitos (com DDD).")
                .opcional(email, "E-mail", 120)
                .erroSe(email != null && !Validador.emailValido(email), "E-mail inválido.")
                .erroSe(dataNascimento == null, "Data de nascimento é obrigatória.")
                .erroSe(dataNascimento != null && dataNascimento.isAfter(LocalDate.now()), "Data de nascimento não pode estar no futuro.")
                .erroSe(dataNascimento != null && dataNascimento.isBefore(LocalDate.of(1900, 1, 1)), "Data de nascimento inválida.")
                .opcional(endereco, "Endereço", 150)
                .opcional(numero, "Número", 10)
                .opcional(bairro, "Bairro", 80)
                .opcional(cidade, "Cidade", 80)
                .erroSe(cep != null && !cep.matches("\\d{8}"), "CEP deve ter 8 dígitos.")
                .lancarSeHouverErros();
    }

    public boolean isNovo() { return idCliente == 0; }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep; }
    public LocalDate getDataCadastro() { return dataCadastro; }
    public void setDataCadastro(LocalDate dataCadastro) { this.dataCadastro = dataCadastro; }
    public List<Animal> getAnimais() { return animais; }
    public void setAnimais(List<Animal> animais) { this.animais = animais; }
}
