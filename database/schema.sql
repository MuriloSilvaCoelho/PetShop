-- ============================================================================
-- PetShop - criação do banco de dados (MySQL 8+)
-- Execute este arquivo inteiro. Ele APAGA e recria as tabelas do schema petshop.
-- ============================================================================
-- Garante UTF-8 na conexão, independente do terminal/cliente usado (acentos corretos).
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS petshop
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE petshop;

DROP TABLE IF EXISTS pagamento;
DROP TABLE IF EXISTS atendimento_servico;
DROP TABLE IF EXISTS atendimento;
DROP TABLE IF EXISTS servico;
DROP TABLE IF EXISTS animal;
DROP TABLE IF EXISTS cliente;

-- Cliente (tutor do animal) -------------------------------------------------
CREATE TABLE cliente (
    id_cliente      INT          NOT NULL AUTO_INCREMENT,
    nome            VARCHAR(120) NOT NULL,
    cpf             CHAR(11)     NOT NULL,
    telefone        VARCHAR(11),
    email           VARCHAR(120),
    data_nascimento DATE         NOT NULL,
    endereco        VARCHAR(150),
    numero          VARCHAR(10),
    bairro          VARCHAR(80),
    cidade          VARCHAR(80),
    cep             CHAR(8),
    data_cadastro   DATE         NOT NULL,
    PRIMARY KEY (id_cliente),
    UNIQUE KEY uk_cliente_cpf (cpf)
) ENGINE = InnoDB;

-- Animal: um cliente tem vários animais (1:n) -------------------------------
CREATE TABLE animal (
    id_animal       INT           NOT NULL AUTO_INCREMENT,
    nome            VARCHAR(80)   NOT NULL,
    especie         VARCHAR(40)   NOT NULL,
    raca            VARCHAR(60),
    sexo            VARCHAR(5)    NOT NULL,            -- MACHO | FEMEA
    data_nascimento DATE,
    peso            DECIMAL(6,2)  NOT NULL,
    cor             VARCHAR(40),
    porte           VARCHAR(10)   NOT NULL,            -- PEQUENO | MEDIO | GRANDE
    observacoes     TEXT,
    alergias        VARCHAR(255),
    id_cliente      INT           NOT NULL,
    PRIMARY KEY (id_animal),
    KEY idx_animal_cliente (id_cliente),
    CONSTRAINT fk_animal_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT ck_animal_peso CHECK (peso > 0)
) ENGINE = InnoDB;

-- Serviço oferecido pela loja ------------------------------------------------
CREATE TABLE servico (
    id_servico      INT           NOT NULL AUTO_INCREMENT,
    nome            VARCHAR(80)   NOT NULL,
    descricao       VARCHAR(255),
    categoria       VARCHAR(40)   NOT NULL,
    valor           DECIMAL(10,2) NOT NULL,
    duracao_minutos INT           NOT NULL,
    ativo           TINYINT(1)    NOT NULL DEFAULT 1,
    data_cadastro   DATE          NOT NULL,
    PRIMARY KEY (id_servico),
    CONSTRAINT ck_servico_valor   CHECK (valor >= 0),
    CONSTRAINT ck_servico_duracao CHECK (duracao_minutos > 0)
) ENGINE = InnoDB;

-- Atendimento: um animal tem vários atendimentos (1:n) ----------------------
CREATE TABLE atendimento (
    id_atendimento   INT           NOT NULL AUTO_INCREMENT,
    data_atendimento DATE          NOT NULL,
    horario          TIME          NOT NULL,
    status           VARCHAR(15)   NOT NULL DEFAULT 'AGENDADO',
    valor_total      DECIMAL(10,2) NOT NULL DEFAULT 0,
    observacoes      TEXT,
    id_animal        INT           NOT NULL,
    PRIMARY KEY (id_atendimento),
    KEY idx_atendimento_data (data_atendimento),
    KEY idx_atendimento_animal (id_animal),
    CONSTRAINT fk_atendimento_animal FOREIGN KEY (id_animal)
        REFERENCES animal (id_animal) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB;

-- Itens do atendimento: relação n:n entre atendimento e serviço.
-- valor_unitario guarda o preço cobrado na data (o preço do serviço pode mudar depois).
CREATE TABLE atendimento_servico (
    id_atendimento INT           NOT NULL,
    id_servico     INT           NOT NULL,
    valor_unitario DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_atendimento, id_servico),
    CONSTRAINT fk_item_atendimento FOREIGN KEY (id_atendimento)
        REFERENCES atendimento (id_atendimento) ON DELETE CASCADE,
    CONSTRAINT fk_item_servico FOREIGN KEY (id_servico)
        REFERENCES servico (id_servico) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Pagamento: relação 1:1 com atendimento (UNIQUE em id_atendimento) ---------
CREATE TABLE pagamento (
    id_pagamento    INT           NOT NULL AUTO_INCREMENT,
    id_atendimento  INT           NOT NULL,
    valor           DECIMAL(10,2) NOT NULL,
    data_pagamento  DATE,
    forma_pagamento VARCHAR(15)   NOT NULL,   -- DINHEIRO | PIX | CARTAO_CREDITO | CARTAO_DEBITO
    status          VARCHAR(10)   NOT NULL DEFAULT 'PENDENTE',  -- PENDENTE | APROVADO | CANCELADO
    PRIMARY KEY (id_pagamento),
    UNIQUE KEY uk_pagamento_atendimento (id_atendimento),
    CONSTRAINT fk_pagamento_atendimento FOREIGN KEY (id_atendimento)
        REFERENCES atendimento (id_atendimento) ON DELETE CASCADE,
    CONSTRAINT ck_pagamento_valor CHECK (valor >= 0)
) ENGINE = InnoDB;
