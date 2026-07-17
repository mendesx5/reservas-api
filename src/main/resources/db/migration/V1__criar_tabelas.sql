CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE local (
                       id BIGSERIAL PRIMARY KEY,
                       nome VARCHAR(120) NOT NULL,
                       descricao TEXT,
                       capacidade_max INTEGER,
                       preco_base NUMERIC(10,2) NOT NULL,
                       ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE adicional (
                           id BIGSERIAL PRIMARY KEY,
                           nome VARCHAR(120) NOT NULL,
                           descricao TEXT,
                           preco NUMERIC(10,2) NOT NULL,
                           ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE cliente (
                         id BIGSERIAL PRIMARY KEY,
                         nome VARCHAR(150) NOT NULL,
                         telefone VARCHAR(20) NOT NULL,
                         email VARCHAR(150),
                         cpf VARCHAR(14)
);

CREATE INDEX idx_cliente_telefone ON cliente (telefone);

CREATE TABLE reserva (
                         id BIGSERIAL PRIMARY KEY,
                         codigo_acesso UUID NOT NULL DEFAULT gen_random_uuid(),
                         cliente_id BIGINT NOT NULL REFERENCES cliente(id),
                         local_id BIGINT NOT NULL REFERENCES local(id),
                         data_inicio TIMESTAMP NOT NULL,
                         data_fim TIMESTAMP NOT NULL,
                         status VARCHAR(30) NOT NULL DEFAULT 'AGUARDANDO_PAGAMENTO',
                         valor_total NUMERIC(10,2) NOT NULL,
                         criada_em TIMESTAMP NOT NULL DEFAULT now(),
                         CONSTRAINT uk_reserva_codigo_acesso UNIQUE (codigo_acesso),
                         CONSTRAINT ck_reserva_periodo CHECK (data_fim > data_inicio)
);

CREATE INDEX idx_reserva_local_periodo ON reserva (local_id, data_inicio, data_fim);
CREATE INDEX idx_reserva_status ON reserva (status);

CREATE TABLE reserva_adicional (
                                   id BIGSERIAL PRIMARY KEY,
                                   reserva_id BIGINT NOT NULL REFERENCES reserva(id),
                                   adicional_id BIGINT NOT NULL REFERENCES adicional(id),
                                   preco_cobrado NUMERIC(10,2) NOT NULL,
                                   quantidade INTEGER NOT NULL DEFAULT 1
);

CREATE INDEX idx_reserva_adicional_reserva ON reserva_adicional (reserva_id);

CREATE TABLE pagamento (
                           id BIGSERIAL PRIMARY KEY,
                           reserva_id BIGINT NOT NULL REFERENCES reserva(id),
                           valor NUMERIC(10,2) NOT NULL,
                           status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
                           metodo VARCHAR(20),
                           gateway_preference_id VARCHAR(100) NOT NULL,
                           checkout_url TEXT NOT NULL,
                           criado_em TIMESTAMP NOT NULL DEFAULT now(),
                           expira_em TIMESTAMP NOT NULL,
                           pago_em TIMESTAMP,
                           CONSTRAINT uk_pagamento_reserva UNIQUE (reserva_id)
);

CREATE TABLE usuario_admin (
                               id BIGSERIAL PRIMARY KEY,
                               email VARCHAR(150) NOT NULL,
                               senha_hash VARCHAR(255) NOT NULL,
                               CONSTRAINT uk_usuario_admin_email UNIQUE (email)
);
