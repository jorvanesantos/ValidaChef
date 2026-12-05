-- =============================================================================
-- Etapa 5 — Script inicial de criação do banco de dados ValidaChef (MySQL)
-- Preserva dados existentes (não utiliza DROP DATABASE nem DROP TABLE).
-- =============================================================================

CREATE DATABASE IF NOT EXISTS validachef
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE validachef;

-- -----------------------------------------------------------------------------
-- 1. RESTAURANTE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS restaurante (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    cnpj VARCHAR(18) NULL,
    telefone VARCHAR(20) NULL,
    email VARCHAR(160) NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_restaurante PRIMARY KEY (id),
    CONSTRAINT uk_restaurante_cnpj UNIQUE (cnpj)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_restaurante_ativo ON restaurante (ativo);

-- -----------------------------------------------------------------------------
-- 2. USUARIO
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    restaurante_id BIGINT NOT NULL,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL DEFAULT 'FUNCIONARIO',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uk_usuario_email UNIQUE (email),
    CONSTRAINT fk_usuario_restaurante FOREIGN KEY (restaurante_id)
        REFERENCES restaurante (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_usuario_perfil CHECK (perfil IN ('ADMIN', 'FUNCIONARIO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_usuario_restaurante ON usuario (restaurante_id);

-- -----------------------------------------------------------------------------
-- 3. INSUMO
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS insumo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    restaurante_id BIGINT NOT NULL,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT NULL,
    categoria VARCHAR(60) NULL,
    unidade_medida VARCHAR(20) NOT NULL,
    estoque_minimo DECIMAL(12, 3) NOT NULL DEFAULT 0.000,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_insumo PRIMARY KEY (id),
    CONSTRAINT uk_insumo_restaurante_nome UNIQUE (restaurante_id, nome),
    CONSTRAINT fk_insumo_restaurante FOREIGN KEY (restaurante_id)
        REFERENCES restaurante (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_insumo_estoque_minimo CHECK (estoque_minimo >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_insumo_restaurante ON insumo (restaurante_id);
CREATE INDEX idx_insumo_restaurante_ativo ON insumo (restaurante_id, ativo);

-- -----------------------------------------------------------------------------
-- 4. LOTE
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS lote (
    id BIGINT NOT NULL AUTO_INCREMENT,
    insumo_id BIGINT NOT NULL,
    numero_lote VARCHAR(60) NULL,
    quantidade_inicial DECIMAL(12, 3) NOT NULL,
    quantidade_disponivel DECIMAL(12, 3) NOT NULL,
    custo_unitario DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    data_entrada DATE NOT NULL,
    data_validade DATE NOT NULL,
    fornecedor VARCHAR(120) NULL,
    local_armazenamento VARCHAR(100) NULL,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_lote PRIMARY KEY (id),
    CONSTRAINT fk_lote_insumo FOREIGN KEY (insumo_id)
        REFERENCES insumo (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_lote_qtd_inicial CHECK (quantidade_inicial > 0),
    CONSTRAINT chk_lote_qtd_disponivel CHECK (quantidade_disponivel >= 0),
    CONSTRAINT chk_lote_custo_unitario CHECK (custo_unitario >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_lote_insumo ON lote (insumo_id);
CREATE INDEX idx_lote_validade ON lote (data_validade);
CREATE INDEX idx_lote_pvps ON lote (insumo_id, data_validade, quantidade_disponivel);

-- -----------------------------------------------------------------------------
-- 5. MOVIMENTACAO
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS movimentacao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    restaurante_id BIGINT NOT NULL,
    lote_id BIGINT NOT NULL,
    usuario_id BIGINT NULL,
    tipo VARCHAR(20) NOT NULL,
    quantidade DECIMAL(12, 3) NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    observacao TEXT NULL,
    data_movimentacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_movimentacao PRIMARY KEY (id),
    CONSTRAINT fk_movimentacao_restaurante FOREIGN KEY (restaurante_id)
        REFERENCES restaurante (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_movimentacao_lote FOREIGN KEY (lote_id)
        REFERENCES lote (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_movimentacao_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_movimentacao_tipo CHECK (tipo IN ('ENTRADA', 'SAIDA', 'DESCARTE', 'AJUSTE')),
    CONSTRAINT chk_movimentacao_quantidade CHECK (quantidade > 0),
    CONSTRAINT chk_movimentacao_motivo_descarte CHECK (
        tipo <> 'DESCARTE' OR CHAR_LENGTH(TRIM(motivo)) > 0
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_movimentacao_restaurante ON movimentacao (restaurante_id);
CREATE INDEX idx_movimentacao_lote ON movimentacao (lote_id);
CREATE INDEX idx_movimentacao_usuario ON movimentacao (usuario_id);
CREATE INDEX idx_movimentacao_data ON movimentacao (restaurante_id, data_movimentacao);
