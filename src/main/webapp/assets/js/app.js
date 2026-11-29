/*
 * Patas & Cia - comportamento das telas.
 * Arquivo externo (sem JavaScript inline) para respeitar a Content-Security-Policy.
 */
(function () {
    'use strict';

    function semAcento(texto) {
        return texto.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
    }

    /* 1. Confirmação antes de enviar formulários destrutivos (data-confirmar="mensagem") */
    document.addEventListener('submit', function (evento) {
        var mensagem = evento.target.getAttribute('data-confirmar');
        if (mensagem && !window.confirm(mensagem)) {
            evento.preventDefault();
        }
    });

    /* 2. Busca instantânea nas tabelas (input[data-filtro-tabela="id-da-tabela"]) */
    document.querySelectorAll('input[data-filtro-tabela]').forEach(function (campo) {
        var tabela = document.getElementById(campo.getAttribute('data-filtro-tabela'));
        var semResultado = document.querySelector('[data-sem-resultado]');
        if (!tabela) { return; }
        campo.addEventListener('input', function () {
            var termo = semAcento(campo.value.trim());
            var termoLimpo = termo.replace(/[^a-z0-9]/g, '');
            var visiveis = 0;
            tabela.querySelectorAll('tbody tr').forEach(function (linha) {
                var texto = semAcento(linha.textContent);
                // também compara só letras e números, para achar "11987654321" em "(11) 98765-4321"
                var corresponde = texto.indexOf(termo) !== -1
                    || (termoLimpo !== '' && texto.replace(/[^a-z0-9]/g, '').indexOf(termoLimpo) !== -1);
                linha.hidden = !corresponde;
                if (corresponde) { visiveis++; }
            });
            if (semResultado) { semResultado.hidden = visiveis > 0; }
        });
    });

    /* 3. Máscaras de CPF, telefone e CEP (o servidor guarda só os dígitos) */
    var mascaras = {
        cpf: function (d) {
            d = d.slice(0, 11);
            return d.replace(/(\d{3})(\d)/, '$1.$2').replace(/(\d{3})(\d)/, '$1.$2').replace(/(\d{3})(\d{1,2})$/, '$1-$2');
        },
        telefone: function (d) {
            d = d.slice(0, 11);
            if (d.length > 10) { return d.replace(/(\d{2})(\d{5})(\d{1,4})/, '($1) $2-$3'); }
            if (d.length > 6) { return d.replace(/(\d{2})(\d{4})(\d{1,4})/, '($1) $2-$3'); }
            if (d.length > 2) { return d.replace(/(\d{2})(\d+)/, '($1) $2'); }
            return d;
        },
        cep: function (d) {
            d = d.slice(0, 8);
            return d.length > 5 ? d.replace(/(\d{5})(\d{1,3})/, '$1-$2') : d;
        }
    };
    document.querySelectorAll('input[data-mascara]').forEach(function (campo) {
        var aplicar = mascaras[campo.getAttribute('data-mascara')];
        if (!aplicar) { return; }
        campo.addEventListener('input', function () {
            campo.value = aplicar(campo.value.replace(/\D/g, ''));
        });
    });

    /* 4. Preenche endereço, bairro e cidade a partir do CEP (ViaCEP). Se falhar, o usuário digita. */
    var campoCep = document.querySelector('input[data-mascara="cep"]');
    if (campoCep) {
        campoCep.addEventListener('blur', function () {
            var cep = campoCep.value.replace(/\D/g, '');
            if (cep.length !== 8) { return; }
            fetch('https://viacep.com.br/ws/' + cep + '/json/')
                .then(function (resposta) { return resposta.ok ? resposta.json() : null; })
                .then(function (dados) {
                    if (!dados || dados.erro) { return; }
                    [['endereco', dados.logradouro], ['bairro', dados.bairro], ['cidade', dados.localidade]]
                        .forEach(function (par) {
                            var alvo = document.getElementById(par[0]);
                            if (alvo && !alvo.value && par[1]) { alvo.value = par[1]; }
                        });
                })
                .catch(function () { /* sem internet ou serviço fora do ar: segue sem preencher */ });
        });
    }

    /* 5. Total e duração estimados ao marcar serviços no agendamento.
          O valor definitivo é sempre calculado pelo servidor com os preços cadastrados. */
    var servicos = document.querySelectorAll('input[data-valor]');
    var campoTotal = document.getElementById('total-estimado');
    var campoDuracao = document.getElementById('duracao-estimada');
    if (servicos.length && campoTotal) {
        var moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
        var atualizar = function () {
            var total = 0;
            var minutos = 0;
            servicos.forEach(function (caixa) {
                if (caixa.checked) {
                    total += parseFloat(caixa.getAttribute('data-valor')) || 0;
                    minutos += parseInt(caixa.getAttribute('data-duracao'), 10) || 0;
                }
            });
            campoTotal.textContent = moeda.format(total);
            if (campoDuracao) {
                var horas = Math.floor(minutos / 60);
                var resto = minutos % 60;
                campoDuracao.textContent = minutos ? 'Duração: ' + (horas ? horas + 'h ' : '') + (resto ? resto + 'min' : '') : '';
            }
        };
        servicos.forEach(function (caixa) { caixa.addEventListener('change', atualizar); });
        atualizar();
    }
})();
