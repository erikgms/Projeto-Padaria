CREATE DATABASE PadariaLID
GO

USE PadariaLID
GO

CREATE TABLE dbo.Produto (
	id_produto	INT IDENTITY(1, 1)	NOT NULL,
	item		VARCHAR(50)			NOT NULL,
	categoria	VARCHAR(30)			NOT NULL,
	descricao	VARCHAR(150)		NOT NULL,
	preco		DECIMAL(10, 2)		NOT NULL,
	estoque		INT					NOT NULL,
	CONSTRAINT PK_Produto PRIMARY KEY (id_produto)
);

CREATE TABLE dbo.Cliente (
	id_cliente		INT IDENTITY(1, 1)	NOT NULL,
	nome			VARCHAR(150)		NOT NULL,
	telefone		CHAR(15)			NOT NULL,
	data_registro	DATETIME2			NOT NULL DEFAULT SYSUTCDATETIME(),
	CONSTRAINT PK_Cliente PRIMARY KEY (id_cliente)
);

CREATE TABLE dbo.Pedido (
	id_pedido	INT IDENTITY(1, 1)	NOT NULL,
	id_cliente	INT					NOT NULL,
	data_pedido	DATETIME2			NOT NULL DEFAULT SYSUTCDATETIME(),
	status		VARCHAR(20)			NOT NULL DEFAULT 'ABERTO', -- pra saber se o pedido ainda esta e aberto, se foi pago ou cancelado
	total		DECIMAL(10, 2)		NOT NULL DEFAULT 0,
	CONSTRAINT PK_Pedido PRIMARY KEY (id_pedido),
	CONSTRAINT FK_Pedido_Cliente FOREIGN KEY (id_cliente) REFERENCES dbo.Cliente(id_cliente)
);

CREATE TABLE dbo.ItemPedido (
	id_pedido		INT				NOT NULL,
	id_produto		INT				NOT NULL,
	quantidade		INT				NOT NULL,
	preco_unitario	DECIMAL(10, 2)	NOT NULL, -- preço na hora da compra
	subtotal AS (quantidade * preco_unitario) PERSISTED,
	CONSTRAINT PK_ItemPedido PRIMARY KEY (id_pedido, id_produto),
	CONSTRAINT FK_ItemPedido_Pedido FOREIGN KEY (id_pedido) REFERENCES dbo.Pedido(id_pedido),
	CONSTRAINT FK_ItemPedido_Produto FOREIGN KEY (id_produto) REFERENCES dbo.Produto(id_produto),
	CONSTRAINT CK_ItemPedido_qtd CHECK (quantidade > 0)
);


CREATE TABLE dbo.Venda (
	id_venda	INT IDENTITY(1, 1)	NOT NULL,
	id_pedido	INT					NOT NULL,
	data_venda	DATETIME2			NOT NULL DEFAULT SYSUTCDATETIME(),
	total_pago	DECIMAL(10, 2)		NOT NULL,
	mtd_pag		VARCHAR(20)			NOT NULL, -- método de Pagamento
	CONSTRAINT PK_Venda PRIMARY KEY (id_venda),
	CONSTRAINT UQ_Venda_Pedido UNIQUE (id_pedido),
	CONSTRAINT FK_Venda_Pedido FOREIGN KEY (id_pedido) REFERENCES dbo.Pedido(id_pedido)
);

--inserts de clientes pra testar o banco (feito por IA)
USE PadariaLID
GO

-- PRODUTOS
INSERT INTO dbo.Produto (item, categoria, descricao, preco, estoque) VALUES
('Pão Francês',          'Pães',       'Pão francês unidade (50g)',                 0.80, 500),
('Pão de Forma',         'Pães',       'Pão de forma tradicional 500g',             8.90, 40),
('Pão de Queijo',        'Salgados',   'Pão de queijo mineiro unidade',             3.50, 120),
('Coxinha',              'Salgados',   'Coxinha de frango com catupiry',            7.00, 60),
('Pastel de Carne',      'Salgados',   'Pastel assado de carne moída',              6.50, 50),
('Esfiha de Carne',      'Salgados',   'Esfiha aberta de carne',                    5.50, 50),
('Bolo de Cenoura',      'Doces',      'Bolo de cenoura com cobertura de chocolate (fatia)', 6.00, 30),
('Sonho',                'Doces',      'Sonho recheado com creme',                  5.00, 40),
('Brigadeiro',           'Doces',      'Brigadeiro tradicional unidade',            3.00, 80),
('Torta de Frango',      'Tortas',     'Torta de frango cremosa (fatia)',           8.00, 25),
('Café Expresso',        'Bebidas',    'Café expresso 50ml',                        4.00, 200),
('Café com Leite',       'Bebidas',    'Café com leite 200ml',                      5.50, 200),
('Suco de Laranja',      'Bebidas',    'Suco natural de laranja 300ml',             8.00, 60),
('Refrigerante Lata',    'Bebidas',    'Refrigerante lata 350ml',                   6.00, 100),
('Água Mineral',         'Bebidas',    'Água mineral sem gás 500ml',                3.00, 150);

-- CLIENTES
INSERT INTO dbo.Cliente (nome, telefone) VALUES
('Maria Aparecida Silva',   '(17) 99712-3456'),
('João Pedro Santos',       '(17) 99654-7821'),
('Ana Carolina Oliveira',   '(17) 98833-1290'),
('Carlos Eduardo Souza',    '(17) 99701-4455'),
('Fernanda Lima',           '(17) 99188-6632'),
('Roberto Almeida',         '(17) 99245-9087');

-- PEDIDOS (id_cliente, status)
INSERT INTO dbo.Pedido (id_cliente, status, total) VALUES
(1, 'PAGO', 0),
(2, 'PAGO', 0),
(3, 'PAGO', 0),
(4, 'PAGO', 0),
(5, 'PAGO', 0),
(1, 'ABERTO', 0);

-- ITENS DOS PEDIDOS (id_pedido, id_produto, quantidade, preco_unitario)
-- Pedido 1: Maria
INSERT INTO dbo.ItemPedido (id_pedido, id_produto, quantidade, preco_unitario) VALUES
(1, 1, 10, 0.80),   -- 10 pães franceses
(1, 12, 2, 5.50),   -- 2 cafés com leite
(1, 7, 1, 6.00);    -- 1 fatia de bolo de cenoura

-- Pedido 2: João
INSERT INTO dbo.ItemPedido (id_pedido, id_produto, quantidade, preco_unitario) VALUES
(2, 4, 2, 7.00),    -- 2 coxinhas
(2, 14, 2, 6.00);   -- 2 refrigerantes

-- Pedido 3: Ana
INSERT INTO dbo.ItemPedido (id_pedido, id_produto, quantidade, preco_unitario) VALUES
(3, 2, 1, 8.90),    -- 1 pão de forma
(3, 3, 6, 3.50),    -- 6 pães de queijo
(3, 13, 1, 8.00);   -- 1 suco de laranja

-- Pedido 4: Carlos
INSERT INTO dbo.ItemPedido (id_pedido, id_produto, quantidade, preco_unitario) VALUES
(4, 5, 3, 6.50),    -- 3 pastéis
(4, 11, 3, 4.00);   -- 3 cafés expresso

-- Pedido 5: Fernanda
INSERT INTO dbo.ItemPedido (id_pedido, id_produto, quantidade, preco_unitario) VALUES
(5, 8, 2, 5.00),    -- 2 sonhos
(5, 9, 4, 3.00),    -- 4 brigadeiros
(5, 15, 1, 3.00);   -- 1 água

-- Pedido 6 (ABERTO): Maria
INSERT INTO dbo.ItemPedido (id_pedido, id_produto, quantidade, preco_unitario) VALUES
(6, 1, 6, 0.80),    -- 6 pães franceses
(6, 10, 1, 8.00);   -- 1 fatia de torta

-- ATUALIZA O TOTAL DE CADA PEDIDO COM A SOMA DOS SUBTOTAIS
UPDATE p
SET p.total = i.soma
FROM dbo.Pedido p
JOIN (
	SELECT id_pedido, SUM(subtotal) AS soma
	FROM dbo.ItemPedido
	GROUP BY id_pedido
) i ON i.id_pedido = p.id_pedido;

-- VENDAS (somente pedidos pagos; total_pago = total do pedido)
INSERT INTO dbo.Venda (id_pedido, total_pago, mtd_pag)
SELECT p.id_pedido, p.total,
	CASE p.id_pedido
		WHEN 1 THEN 'PIX'
		WHEN 2 THEN 'Cartão Débito'
		WHEN 3 THEN 'Dinheiro'
		WHEN 4 THEN 'Cartão Crédito'
		WHEN 5 THEN 'PIX'
	END
FROM dbo.Pedido p
WHERE p.status = 'PAGO';

SELECT * FROM dbo.Produto
SELECT * FROM dbo.Cliente
SELECT * FROM dbo.Pedido
SELECT * FROM dbo.ItemPedido
SELECT * FROM dbo.Venda