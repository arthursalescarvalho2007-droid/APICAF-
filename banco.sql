-- Script do banco da cafeteria (PostgreSQL / Supabase).
-- Para rodar: Supabase > SQL Editor > New query > cole tudo > Run.
-- ATENCAO: apaga as tabelas antigas e cria tudo de novo.

DROP TABLE IF EXISTS itens_comanda;
DROP TABLE IF EXISTS comandas;
DROP TABLE IF EXISTS produtos;
DROP TABLE IF EXISTS usuarios;

-- Funcionarios que usam o sistema (tambem e a tabela do login).
CREATE TABLE usuarios (
    id_usuario SERIAL PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    login      VARCHAR(50)  NOT NULL UNIQUE,
    senha      VARCHAR(50)  NOT NULL
);

-- Cardapio.
CREATE TABLE produtos (
    id_produto SERIAL PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,
    categoria  VARCHAR(30)  NOT NULL,
    preco      NUMERIC(8,2) NOT NULL CHECK (preco >= 0)
);

-- Tabela principal: cada comanda e a conta de um cliente numa mesa.
CREATE TABLE comandas (
    id_comanda SERIAL PRIMARY KEY,
    cliente    VARCHAR(100) NOT NULL,
    mesa       INTEGER      NOT NULL CHECK (mesa > 0),
    status     VARCHAR(10)  NOT NULL DEFAULT 'ABERTA',
    id_usuario INTEGER      NOT NULL REFERENCES usuarios(id_usuario)
);

-- Produtos pedidos em cada comanda.
CREATE TABLE itens_comanda (
    id_item        SERIAL PRIMARY KEY,
    id_comanda     INTEGER      NOT NULL REFERENCES comandas(id_comanda) ON DELETE CASCADE,
    id_produto     INTEGER      NOT NULL REFERENCES produtos(id_produto),
    quantidade     INTEGER      NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(8,2) NOT NULL
);

-- Bloqueia a API publica do Supabase. O programa Java entra como dono e continua com acesso.
ALTER TABLE usuarios      ENABLE ROW LEVEL SECURITY;
ALTER TABLE produtos      ENABLE ROW LEVEL SECURITY;
ALTER TABLE comandas      ENABLE ROW LEVEL SECURITY;
ALTER TABLE itens_comanda ENABLE ROW LEVEL SECURITY;

-- Dados de exemplo. Login do sistema: admin / cafeteria123
INSERT INTO usuarios (nome, login, senha) VALUES ('Administrador', 'admin', 'cafeteria123');

INSERT INTO produtos (nome, categoria, preco) VALUES
    ('Cafe espresso', 'Bebida', 6.00),
    ('Cappuccino', 'Bebida', 10.00),
    ('Cafe latte', 'Bebida', 11.00),
    ('Pao de queijo', 'Alimento', 7.00),
    ('Croissant', 'Alimento', 9.00),
    ('Brownie', 'Alimento', 8.00),
    ('Cheesecake', 'Alimento', 14.00);

INSERT INTO comandas (cliente, mesa, id_usuario) VALUES ('Maria', 3, 1);
INSERT INTO itens_comanda (id_comanda, id_produto, quantidade, preco_unitario) VALUES
    (1, 2, 2, 10.00),
    (1, 5, 1, 9.00);

-- Relacoes:
-- usuarios 1 --- N comandas
-- comandas 1 --- N itens_comanda
-- produtos 1 --- N itens_comanda
