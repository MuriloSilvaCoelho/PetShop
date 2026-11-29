-- ============================================================================
-- PetShop - dados de exemplo (opcional). Rode depois do schema.sql.
-- As datas são relativas a hoje, então a tela inicial sempre terá movimento.
-- ============================================================================
-- Garante UTF-8 na conexão, independente do terminal/cliente usado (acentos corretos).
SET NAMES utf8mb4;

USE petshop;

INSERT INTO cliente (id_cliente, nome, cpf, telefone, email, data_nascimento, endereco, numero, bairro, cidade, cep, data_cadastro) VALUES
(1, 'Marina Albuquerque Souza', '52998224725', '11987654321', 'marina.souza@email.com', '1990-04-12', 'Rua Barão de Jaceguai', '1020', 'Centro',     'Mogi das Cruzes', '08710000', DATE_SUB(CURDATE(), INTERVAL 120 DAY)),
(2, 'Rafael Tavares Lima',       '11144477735', '11976543210', 'rafael.lima@email.com',    '1985-09-30', 'Avenida Francisco Rodrigues Filho', '455', 'Mogilar', 'Mogi das Cruzes', '08773000', DATE_SUB(CURDATE(), INTERVAL 80 DAY)),
(3, 'Camila Ferreira Nunes',     '39053344705', '1147291234',  'camila.nunes@email.com',   '1998-01-22', 'Rua Doutor Deodato Wertheimer', '88', 'Vila Oliveira', 'Mogi das Cruzes', '08735000', DATE_SUB(CURDATE(), INTERVAL 45 DAY)),
(4, 'Bruno Henrique Castro',     '16899535009', '11965432109', NULL,                       '1979-12-03', 'Rua Padre Saul Bastos', '310', 'Braz Cubas', 'Mogi das Cruzes', '08745000', DATE_SUB(CURDATE(), INTERVAL 10 DAY));

INSERT INTO animal (id_animal, nome, especie, raca, sexo, data_nascimento, peso, cor, porte, observacoes, alergias, id_cliente) VALUES
(1, 'Thor',    'Cachorro', 'Golden Retriever', 'MACHO', '2020-03-15', 32.50, 'Dourado',          'GRANDE',  'Gosta de petiscos; fica nervoso com o secador.', NULL, 1),
(2, 'Mel',     'Gato',     'SRD',              'FEMEA', '2021-07-02',  4.20, 'Caramelo',         'PEQUENO', NULL, 'Shampoo com perfume', 1),
(3, 'Bolinha', 'Cachorro', 'Shih Tzu',         'MACHO', DATE_SUB(CURDATE(), INTERVAL 7 YEAR),  7.80, 'Branco e marrom', 'PEQUENO', NULL, NULL, 2),
(4, 'Luna',    'Cachorro', 'Border Collie',    'FEMEA', '2022-05-20', 18.00, 'Preto e branco',   'MEDIO',   'Muito ativa.', NULL, 3),
(5, 'Pipoca',  'Coelho',   'Mini Lion',        'FEMEA', '2023-02-14',  1.90, 'Branco',           'PEQUENO', NULL, NULL, 3),
(6, 'Zeca',    'Cachorro', 'Vira-lata',        'MACHO', NULL,         14.30, 'Marrom',           'MEDIO',   'Resgatado; idade aproximada.', NULL, 4);

INSERT INTO servico (id_servico, nome, descricao, categoria, valor, duracao_minutos, ativo, data_cadastro) VALUES
(1, 'Banho simples',          'Shampoo neutro, secagem e perfume.',        'Banho e tosa', 50.00,  60, 1, CURDATE()),
(2, 'Banho e tosa higiênica', 'Banho completo com tosa de higiene.',       'Banho e tosa', 80.00,  90, 1, CURDATE()),
(3, 'Tosa completa',          'Máquina ou tesoura, conforme a raça.',      'Banho e tosa', 95.00,  90, 1, CURDATE()),
(4, 'Consulta veterinária',   'Avaliação clínica geral.',                  'Veterinário', 120.00,  40, 1, CURDATE()),
(5, 'Vacina V10',             'Dose única, com carteirinha atualizada.',   'Veterinário',  95.00,  20, 1, CURDATE()),
(6, 'Corte de unhas',         'Corte e lixamento.',                        'Estética',     25.00,  15, 1, CURDATE()),
(7, 'Spa de ozônio',          'Temporariamente indisponível.',             'Estética',    150.00,  60, 0, CURDATE());

INSERT INTO atendimento (id_atendimento, data_atendimento, horario, status, valor_total, observacoes, id_animal) VALUES
(1, CURDATE(),                          '09:00:00', 'EM_ANDAMENTO', 105.00, 'Cuidado com o secador.', 1),
(2, CURDATE(),                          '10:30:00', 'AGENDADO',      50.00, NULL, 3),
(3, CURDATE(),                          '14:00:00', 'AGENDADO',     215.00, 'Trazer a carteirinha de vacinação.', 4),
(4, DATE_SUB(CURDATE(), INTERVAL 1 DAY),'15:00:00', 'CONCLUIDO',     75.00, NULL, 2),
(5, DATE_SUB(CURDATE(), INTERVAL 3 DAY),'11:00:00', 'CONCLUIDO',     95.00, NULL, 6),
(6, DATE_ADD(CURDATE(), INTERVAL 2 DAY),'09:30:00', 'AGENDADO',      95.00, NULL, 5),
(7, DATE_SUB(CURDATE(), INTERVAL 5 DAY),'16:00:00', 'CANCELADO',     80.00, 'Tutor desmarcou.', 3);

INSERT INTO atendimento_servico (id_atendimento, id_servico, valor_unitario) VALUES
(1, 2, 80.00), (1, 6, 25.00),
(2, 1, 50.00),
(3, 4, 120.00), (3, 5, 95.00),
(4, 1, 50.00), (4, 6, 25.00),
(5, 3, 95.00),
(6, 5, 95.00),
(7, 2, 80.00);

INSERT INTO pagamento (id_atendimento, valor, data_pagamento, forma_pagamento, status) VALUES
(1, 105.00, NULL,                                'PIX',            'PENDENTE'),
(2,  50.00, NULL,                                'CARTAO_CREDITO', 'PENDENTE'),
(3, 215.00, NULL,                                'PIX',            'PENDENTE'),
(4,  75.00, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'PIX',            'APROVADO'),
(5,  95.00, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'CARTAO_DEBITO',  'APROVADO'),
(6,  95.00, NULL,                                'PIX',            'PENDENTE'),
(7,  80.00, NULL,                                'DINHEIRO',       'CANCELADO');
