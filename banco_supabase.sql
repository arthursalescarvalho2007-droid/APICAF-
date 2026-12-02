-- Rode este arquivo no SQL Editor de um projeto Supabase novo.

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS produtos (
    id_produto SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    categoria VARCHAR(30) NOT NULL,
    preco NUMERIC(8,2) NOT NULL CHECK (preco >= 0)
);

CREATE TABLE IF NOT EXISTS comandas (
    id_comanda SERIAL PRIMARY KEY,
    cliente VARCHAR(100) NOT NULL,
    mesa INTEGER NOT NULL CHECK (mesa > 0),
    status VARCHAR(10) NOT NULL DEFAULT 'ABERTA',
    id_usuario INTEGER NOT NULL REFERENCES usuarios(id_usuario)
);

CREATE TABLE IF NOT EXISTS itens_comanda (
    id_item SERIAL PRIMARY KEY,
    id_comanda INTEGER NOT NULL REFERENCES comandas(id_comanda) ON DELETE CASCADE,
    id_produto INTEGER NOT NULL REFERENCES produtos(id_produto),
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    preco_unitario NUMERIC(8,2) NOT NULL
);

ALTER TABLE usuarios ENABLE ROW LEVEL SECURITY;
ALTER TABLE produtos ENABLE ROW LEVEL SECURITY;
ALTER TABLE comandas ENABLE ROW LEVEL SECURITY;
ALTER TABLE itens_comanda ENABLE ROW LEVEL SECURITY;

INSERT INTO usuarios (nome, login, senha)
VALUES ('Administrador', 'admin', 'cafeteria123')
ON CONFLICT (login) DO NOTHING;

INSERT INTO produtos (nome, categoria, preco)
SELECT dados.nome, dados.categoria, dados.preco
FROM (VALUES
    ('Cafe espresso', 'Bebida', 6.00),
    ('Cappuccino', 'Bebida', 10.00),
    ('Cafe latte', 'Bebida', 11.00),
    ('Pao de queijo', 'Alimento', 7.00),
    ('Croissant', 'Alimento', 9.00),
    ('Brownie', 'Alimento', 8.00),
    ('Cheesecake', 'Alimento', 14.00)
) AS dados(nome, categoria, preco)
WHERE NOT EXISTS (
    SELECT 1 FROM produtos produto_existente WHERE produto_existente.nome = dados.nome
);
