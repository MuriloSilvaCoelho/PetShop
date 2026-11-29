package com.mycompany.petshop.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Formatação para exibição. Estes métodos são expostos às páginas JSP como funções
 * EL (veja WEB-INF/petshop.tld): o JSTL 1.2 não formata java.time.
 */
public final class Formatador {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter EXTENSO = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", PT_BR);

    private Formatador() {
    }

    public static String data(LocalDate data) {
        return data == null ? "" : DATA.format(data);
    }

    public static String hora(LocalTime hora) {
        return hora == null ? "" : HORA.format(hora);
    }

    public static String dataExtenso(LocalDate data) {
        return data == null ? "" : EXTENSO.format(data);
    }

    public static String moeda(BigDecimal valor) {
        return valor == null ? "" : NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }

    /** Número com vírgula decimal e no máximo 2 casas (ex.: 32,5). */
    public static String numero(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        NumberFormat formato = NumberFormat.getNumberInstance(PT_BR);
        formato.setMaximumFractionDigits(2);
        formato.setMinimumFractionDigits(0);
        return formato.format(valor);
    }

    public static String cpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf == null ? "" : cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }

    public static String telefone(String telefone) {
        if (telefone == null) {
            return "";
        }
        if (telefone.length() == 11) {
            return "(" + telefone.substring(0, 2) + ") " + telefone.substring(2, 7) + "-" + telefone.substring(7);
        }
        if (telefone.length() == 10) {
            return "(" + telefone.substring(0, 2) + ") " + telefone.substring(2, 6) + "-" + telefone.substring(6);
        }
        return telefone;
    }

    public static String cep(String cep) {
        if (cep == null || cep.length() != 8) {
            return cep == null ? "" : cep;
        }
        return cep.substring(0, 5) + "-" + cep.substring(5);
    }

    /** Idade em texto: "3 anos e 2 meses", "8 meses" ou "menos de 1 mês". */
    public static String idade(LocalDate nascimento) {
        if (nascimento == null || nascimento.isAfter(LocalDate.now())) {
            return "";
        }
        Period periodo = Period.between(nascimento, LocalDate.now());
        int anos = periodo.getYears();
        int meses = periodo.getMonths();
        if (anos == 0 && meses == 0) {
            return "menos de 1 mês";
        }
        String textoAnos = anos + (anos == 1 ? " ano" : " anos");
        String textoMeses = meses + (meses == 1 ? " mês" : " meses");
        if (anos == 0) {
            return textoMeses;
        }
        return meses == 0 ? textoAnos : textoAnos + " e " + textoMeses;
    }
}
