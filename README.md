# 🥖 Padaria LID

Sistema desktop de gestão para o proprietário de uma padaria: cadastro de produtos e clientes, registro de pedidos (com itens) e controle de vendas (pagamentos).

Projeto acadêmico do curso de Ciência da Computação (UNIP).

## Telas

![Painel do Proprietário](docs/img/menu.png)

![Gerenciamento de Pedidos](docs/img/pedidos.png)

![Cadastro de Produtos](docs/img/produtos.png)

## Funcionalidades

- **Produtos**: cadastrar, listar, alterar e excluir (nome, categoria, descrição, preço e estoque)
- **Clientes**: cadastrar, listar, alterar e excluir (nome e telefone)
- **Pedidos**: criar pedidos com vários itens; o total é calculado a partir dos itens; status `ABERTO`, `PAGO` ou `CANCELADO`
- **Vendas**: registrar o pagamento de um pedido (dinheiro, cartão de crédito/débito, Pix ou vale-alimentação)

## Tecnologias

- Java 24 (Swing)
- NetBeans 25
- SQL Server + JDBC (`mssql-jdbc`)
- Arquitetura em camadas: `Model`, `View` e `Controller`

## Estrutura do projeto

```
Padaria/
├── src/
│   ├── Model/        # Classes de dados e conexão com o banco
│   ├── View/         # Telas (JFrame Form do NetBeans)
│   └── Controller/   # Regras de negócio e acesso ao banco (SQL)
├── docs/             # Manual do usuário
├── CriacaoPadariaLID.sql
└── config.example.properties
```

## Como executar

**Pré-requisitos:** JDK 24, NetBeans e SQL Server instalados.

1. **Clone o repositório**
   ```
   git clone https://github.com/erikgms/Projeto-Padaria.git
   ```
2. **Crie o banco**: abra o `CriacaoPadariaLID.sql` no SQL Server Management Studio e execute (cria o banco `PadariaLID`, as tabelas e dados de exemplo).
3. **Baixe o driver JDBC**: [mssql-jdbc](https://learn.microsoft.com/sql/connect/jdbc/download-microsoft-jdbc-driver-for-sql-server) (versão `jre8`/`13.6.0` ou compatível) e coloque o `.jar` na pasta `lib/` do projeto.
4. **Configure a conexão**: copie `config.example.properties` para `config.properties` e preencha host, usuário e senha.
5. **Abra no NetBeans** (File > Open Project), confirme que o driver está em Libraries e execute a classe `View.frmMenu`.

## Modelo do banco

Tabelas: `Produto`, `Cliente`, `Pedido`, `ItemPedido` e `Venda`.

## Documentação

O passo a passo de uso do sistema está em [`docs/manual-usuario.pdf`](docs/manual-usuario.pdf).

## Autores

- **Erik**: [GitHub](https://github.com/erikgms) | [LinkedIn](https://www.linkedin.com/in/erikgms)
- **Gabriel**: [GitHub](https://github.com/GabrielRCunha07) | [LinkedIn](https://www.linkedin.com/in/gabrielrcunha07)   
  