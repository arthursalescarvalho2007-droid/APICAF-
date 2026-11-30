# Cafe Moreno - sistema de comandas (Java + Supabase)

Programa de console para uma cafeteria: cadastra produtos, usuarios, abre comandas
(a conta de cada cliente) e lanca os itens pedidos. Tudo e salvo no banco PostgreSQL do Supabase.

## O que tem aqui
| Arquivo | Para que serve |
|---|---|
| `banco.sql` | Cria as 4 tabelas e os dados de exemplo no Supabase |
| `pom.xml` | Maven: baixa o driver JDBC do PostgreSQL |
| `src/main/java/br/com/cafeteria/Main.java` | Todo o programa (comentado) |

## Tabelas
- `usuarios` (id_usuario, nome, login, senha) - quem entra no sistema
- `produtos` (id_produto, nome, categoria, preco) - cardapio
- `comandas` (id_comanda, cliente, mesa, status, id_usuario) - tabela principal
- `itens_comanda` (id_item, id_comanda, id_produto, quantidade, preco_unitario)

Relacoes: um usuario tem varias comandas; uma comanda tem varios itens; um produto aparece em varios itens.

## Como rodar no IntelliJ
1. `File > Open` e escolha a pasta `cafeteria` (onde esta o `pom.xml`). Aguarde o Maven baixar o driver.
2. Abra `Main.java` e clique no triangulo verde ao lado de `main`.
3. O programa pede a **senha do banco** (a senha do Supabase em *Project Settings > Database*). Ela e digitada, nao fica no codigo.
4. Faca login: **admin / cafeteria123**.

Pelo terminal: `mvn compile exec:java`

## Como o banco foi preparado
O `banco.sql` ja foi executado no projeto Supabase **Cafeteria** (tabelas antigas apagadas e recriadas).
Para refazer: Supabase > SQL Editor > New query > cole o `banco.sql` > Run.

## Menu do programa
- **Produtos / Usuarios / Comandas / Itens**: incluir, alterar, excluir, pesquisar por 2 campos (texto parcial),
  pesquisar pelo codigo (PK) e listar. Para alterar/excluir, o programa primeiro pesquisa e mostra o codigo.
- Ao incluir comanda ou item, o programa lista usuarios/produtos/comandas para voce escolher o codigo (chave estrangeira).
- **Consultas**: juncao de 2, 3 e 4 tabelas, total de cada comanda e produtos mais vendidos.
- **Testar conexao** com o banco.
- Mensagens de erro explicam o problema (codigo inexistente, valor repetido, valor invalido...).

## Conceitos usados (para explicar ao professor)
- `DriverManager.getConnection` abre a conexao JDBC.
- `PreparedStatement` com `?` evita SQL injection e coloca os valores digitados no SQL.
- `executeUpdate` para INSERT/UPDATE/DELETE; `executeQuery` + `ResultSet` para SELECT.
- `ILIKE '%texto%'` faz a pesquisa parcial sem diferenciar maiusculas de minusculas.
- `JOIN` liga tabelas pelas chaves; `LEFT JOIN` + `SUM` + `GROUP BY` calcula o total de cada comanda.
- O preco do produto e copiado para `preco_unitario` ao lancar o item, assim a conta nao muda se o cardapio mudar.
- So e possivel mexer em itens de comandas **ABERTAS**.
