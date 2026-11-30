package br.com.cafeteria;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Scanner;

/*
 * SISTEMA DE COMANDAS DE UMA CAFETERIA (Java + JDBC + Supabase/PostgreSQL)
 *
 * Tabelas: usuarios, produtos, comandas, itens_comanda (veja o banco.sql).
 * O programa roda no console: mostra um menu, le o que a pessoa digita
 * e executa comandos SQL no banco.
 */
public class Main {

    // Dados de conexao com o Supabase (Project Settings > Database > Connection string).
    private static final String ENDERECO = "jdbc:postgresql://aws-1-us-east-1.pooler.supabase.com:5432/postgres?sslmode=require";
    private static final String USUARIO_BANCO = "postgres.alhwkrvkausblvbfhfgv";

    private static final Scanner teclado = new Scanner(System.in);
    private static Connection conexao;
    private static int idUsuarioLogado;

    // ---------------------------------------------------------------
    // INICIO DO PROGRAMA
    // ---------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("=== CAFE MORENO ===");
        // A senha do banco e digitada aqui para nao ficar escrita no codigo.
        String senhaBanco = ler("Senha do banco (Supabase): ");

        try {
            conexao = DriverManager.getConnection(ENDERECO, USUARIO_BANCO, senhaBanco);
            System.out.println("Conectado ao banco de dados!\n");

            if (fazerLogin()) {
                menuPrincipal();
            }
        } catch (SQLException erro) {
            System.out.println("Nao foi possivel conectar ao Supabase.");
            System.out.println("Confira a senha do banco e a internet.");
            System.out.println("Detalhe: " + erro.getMessage());
        } finally {
            try {
                if (conexao != null) conexao.close();
            } catch (SQLException erro) {
                System.out.println("Erro ao fechar a conexao.");
            }
        }
    }

    // Procura o login e a senha na tabela usuarios. O ? recebe o texto digitado.
    // A pessoa tem 3 tentativas.
    private static boolean fazerLogin() throws SQLException {
        for (int tentativa = 1; tentativa <= 3; tentativa++) {
            System.out.println("--- LOGIN ---");
            String login = lerTexto("Login: ");
            String senha = lerTexto("Senha: ");

            String sql = "SELECT id_usuario, nome FROM usuarios WHERE login = ? AND senha = ?";
            PreparedStatement consulta = conexao.prepareStatement(sql);
            consulta.setString(1, login);
            consulta.setString(2, senha);
            ResultSet resultado = consulta.executeQuery();

            if (resultado.next()) {
                idUsuarioLogado = resultado.getInt("id_usuario");
                System.out.println("Bem-vindo(a), " + resultado.getString("nome") + "!");
                resultado.close();
                consulta.close();
                return true;
            }
            resultado.close();
            consulta.close();
            System.out.println("Login ou senha incorretos. Tentativa " + tentativa + " de 3.\n");
        }
        return false;
    }

    // ---------------------------------------------------------------
    // MENU PRINCIPAL
    // ---------------------------------------------------------------
    private static void menuPrincipal() {
        int opcao;
        do {
            System.out.println("\n===== MENU PRINCIPAL =====");
            System.out.println("1 - Produtos");
            System.out.println("2 - Usuarios");
            System.out.println("3 - Comandas");
            System.out.println("4 - Itens das comandas");
            System.out.println("5 - Consultas com juncao de tabelas");
            System.out.println("6 - Testar conexao com o banco");
            System.out.println("0 - Sair");
            opcao = lerInt("Escolha: ");

            if (opcao == 1) menuProdutos();
            else if (opcao == 2) menuUsuarios();
            else if (opcao == 3) menuComandas();
            else if (opcao == 4) menuItens();
            else if (opcao == 5) menuConsultas();
            else if (opcao == 6) testarConexao();
            else if (opcao == 0) System.out.println("Ate logo!");
            else System.out.println("Opcao invalida. Escolha uma opcao da lista.");
        } while (opcao != 0);
    }

    // ---------------------------------------------------------------
    // PRODUTOS
    // ---------------------------------------------------------------
    private static void menuProdutos() {
        int opcao;
        do {
            System.out.println("\n--- PRODUTOS ---");
            System.out.println("1 - Incluir");
            System.out.println("2 - Alterar");
            System.out.println("3 - Excluir");
            System.out.println("4 - Pesquisar por nome e categoria");
            System.out.println("5 - Pesquisar pelo codigo");
            System.out.println("6 - Listar todos");
            System.out.println("0 - Voltar");
            opcao = lerInt("Escolha: ");

            if (opcao == 1) {
                String nome = lerTexto("Nome: ");
                String categoria = lerTexto("Categoria (Bebida ou Alimento): ");
                double preco = lerPreco("Preco: ");
                executar("INSERT INTO produtos (nome, categoria, preco) VALUES (?, ?, ?)",
                        nome, categoria, preco);

            } else if (opcao == 2) {
                // Para alterar: primeiro pesquisa, depois digita o codigo.
                pesquisarProdutos();
                int id = lerInt("Codigo do produto que sera alterado: ");
                String nome = lerTexto("Novo nome: ");
                String categoria = lerTexto("Nova categoria: ");
                double preco = lerPreco("Novo preco: ");
                executar("UPDATE produtos SET nome = ?, categoria = ?, preco = ? WHERE id_produto = ?",
                        nome, categoria, preco, id);

            } else if (opcao == 3) {
                pesquisarProdutos();
                int id = lerInt("Codigo do produto que sera excluido: ");
                executar("DELETE FROM produtos WHERE id_produto = ?", id);

            } else if (opcao == 4) {
                pesquisarProdutos();

            } else if (opcao == 5) {
                int id = lerInt("Codigo do produto: ");
                mostrar("SELECT * FROM produtos WHERE id_produto = ?", id);

            } else if (opcao == 6) {
                mostrar("SELECT * FROM produtos ORDER BY categoria, nome");

            } else if (opcao != 0) {
                System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    // Pesquisa por dois campos (nome e categoria). ILIKE ignora maiusculas/minusculas
    // e o % permite digitar so uma parte. Se a pessoa deixar vazio, mostra tudo.
    private static void pesquisarProdutos() {
        String nome = ler("Parte do nome (Enter para todos): ");
        String categoria = ler("Parte da categoria (Enter para todas): ");
        mostrar("SELECT * FROM produtos WHERE nome ILIKE ? AND categoria ILIKE ? ORDER BY nome",
                "%" + nome + "%", "%" + categoria + "%");
    }

    // ---------------------------------------------------------------
    // USUARIOS
    // ---------------------------------------------------------------
    private static void menuUsuarios() {
        int opcao;
        do {
            System.out.println("\n--- USUARIOS ---");
            System.out.println("1 - Incluir");
            System.out.println("2 - Alterar");
            System.out.println("3 - Excluir");
            System.out.println("4 - Pesquisar por nome e login");
            System.out.println("5 - Pesquisar pelo codigo");
            System.out.println("6 - Listar todos");
            System.out.println("0 - Voltar");
            opcao = lerInt("Escolha: ");

            if (opcao == 1) {
                String nome = lerTexto("Nome: ");
                String login = lerTexto("Login: ");
                String senha = lerTexto("Senha: ");
                executar("INSERT INTO usuarios (nome, login, senha) VALUES (?, ?, ?)",
                        nome, login, senha);

            } else if (opcao == 2) {
                pesquisarUsuarios();
                int id = lerInt("Codigo do usuario que sera alterado: ");
                String nome = lerTexto("Novo nome: ");
                String senha = lerTexto("Nova senha: ");
                executar("UPDATE usuarios SET nome = ?, senha = ? WHERE id_usuario = ?",
                        nome, senha, id);

            } else if (opcao == 3) {
                pesquisarUsuarios();
                int id = lerInt("Codigo do usuario que sera excluido: ");
                if (id == idUsuarioLogado) {
                    System.out.println("Voce nao pode excluir o usuario que esta logado.");
                } else {
                    executar("DELETE FROM usuarios WHERE id_usuario = ?", id);
                }

            } else if (opcao == 4) {
                pesquisarUsuarios();

            } else if (opcao == 5) {
                int id = lerInt("Codigo do usuario: ");
                mostrar("SELECT id_usuario, nome, login FROM usuarios WHERE id_usuario = ?", id);

            } else if (opcao == 6) {
                mostrar("SELECT id_usuario, nome, login FROM usuarios ORDER BY nome");

            } else if (opcao != 0) {
                System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    private static void pesquisarUsuarios() {
        String nome = ler("Parte do nome (Enter para todos): ");
        String login = ler("Parte do login (Enter para todos): ");
        mostrar("SELECT id_usuario, nome, login FROM usuarios WHERE nome ILIKE ? AND login ILIKE ? ORDER BY nome",
                "%" + nome + "%", "%" + login + "%");
    }

    // ---------------------------------------------------------------
    // COMANDAS (tabela principal)
    // ---------------------------------------------------------------
    private static void menuComandas() {
        int opcao;
        do {
            System.out.println("\n--- COMANDAS ---");
            System.out.println("1 - Abrir comanda");
            System.out.println("2 - Alterar cliente e mesa");
            System.out.println("3 - Excluir");
            System.out.println("4 - Pesquisar por cliente e status");
            System.out.println("5 - Pesquisar pelo codigo");
            System.out.println("6 - Listar todas");
            System.out.println("7 - Fechar comanda");
            System.out.println("0 - Voltar");
            opcao = lerInt("Escolha: ");

            if (opcao == 1) {
                String cliente = lerTexto("Nome do cliente: ");
                int mesa = lerInt("Numero da mesa: ");
                // A comanda tem uma chave estrangeira (id_usuario). Por isso
                // mostramos a lista de usuarios para escolher o atendente.
                mostrar("SELECT id_usuario, nome FROM usuarios ORDER BY nome");
                int idAtendente = lerInt("Codigo do atendente: ");
                executar("INSERT INTO comandas (cliente, mesa, status, id_usuario) VALUES (?, ?, 'ABERTA', ?)",
                        cliente, mesa, idAtendente);
                System.out.println("Veja o codigo da comanda em 'Listar todas' para lancar os itens.");

            } else if (opcao == 2) {
                pesquisarComandas();
                int id = lerInt("Codigo da comanda que sera alterada: ");
                String cliente = lerTexto("Novo nome do cliente: ");
                int mesa = lerInt("Nova mesa: ");
                executar("UPDATE comandas SET cliente = ?, mesa = ? WHERE id_comanda = ?",
                        cliente, mesa, id);

            } else if (opcao == 3) {
                pesquisarComandas();
                int id = lerInt("Codigo da comanda que sera excluida (apaga os itens dela): ");
                executar("DELETE FROM comandas WHERE id_comanda = ?", id);

            } else if (opcao == 4) {
                pesquisarComandas();

            } else if (opcao == 5) {
                int id = lerInt("Codigo da comanda: ");
                mostrar("SELECT * FROM comandas WHERE id_comanda = ?", id);

            } else if (opcao == 6) {
                mostrar("SELECT * FROM comandas ORDER BY id_comanda");

            } else if (opcao == 7) {
                mostrar("SELECT * FROM comandas WHERE status = 'ABERTA' ORDER BY id_comanda");
                int id = lerInt("Codigo da comanda que sera fechada: ");
                executar("UPDATE comandas SET status = 'FECHADA' WHERE id_comanda = ? AND status = 'ABERTA'", id);
                mostrarTotal(id);

            } else if (opcao != 0) {
                System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    private static void pesquisarComandas() {
        String cliente = ler("Parte do nome do cliente (Enter para todos): ");
        String status = ler("Status - ABERTA ou FECHADA (Enter para todos): ");
        mostrar("SELECT * FROM comandas WHERE cliente ILIKE ? AND status ILIKE ? ORDER BY id_comanda",
                "%" + cliente + "%", "%" + status + "%");
    }

    // ---------------------------------------------------------------
    // ITENS DA COMANDA (liga uma comanda a um produto)
    // ---------------------------------------------------------------
    private static void menuItens() {
        int opcao;
        do {
            System.out.println("\n--- ITENS DAS COMANDAS ---");
            System.out.println("1 - Adicionar produto a uma comanda");
            System.out.println("2 - Alterar quantidade");
            System.out.println("3 - Excluir item");
            System.out.println("4 - Pesquisar por produto e cliente");
            System.out.println("5 - Pesquisar pelo codigo");
            System.out.println("6 - Listar todos");
            System.out.println("0 - Voltar");
            opcao = lerInt("Escolha: ");

            if (opcao == 1) {
                // Duas chaves estrangeiras: mostramos as listas para escolher.
                mostrar("SELECT id_comanda, cliente, mesa FROM comandas WHERE status = 'ABERTA' ORDER BY id_comanda");
                int idComanda = lerInt("Codigo da comanda: ");
                mostrar("SELECT id_produto, nome, preco FROM produtos ORDER BY nome");
                int idProduto = lerInt("Codigo do produto: ");
                int quantidade = lerInt("Quantidade: ");
                // O preco do produto e copiado para o item, assim a conta
                // nao muda se o preco do cardapio mudar depois.
                // So funciona se a comanda estiver ABERTA.
                String sql = "INSERT INTO itens_comanda (id_comanda, id_produto, quantidade, preco_unitario) "
                        + "SELECT c.id_comanda, p.id_produto, CAST(? AS INTEGER), p.preco "
                        + "FROM comandas c, produtos p "
                        + "WHERE c.id_comanda = ? AND p.id_produto = ? AND c.status = 'ABERTA'";
                executar(sql, quantidade, idComanda, idProduto);

            } else if (opcao == 2) {
                pesquisarItens();
                int id = lerInt("Codigo do item que sera alterado: ");
                int quantidade = lerInt("Nova quantidade: ");
                executar("UPDATE itens_comanda SET quantidade = ? WHERE id_item = ? "
                        + "AND id_comanda IN (SELECT id_comanda FROM comandas WHERE status = 'ABERTA')",
                        quantidade, id);

            } else if (opcao == 3) {
                pesquisarItens();
                int id = lerInt("Codigo do item que sera excluido: ");
                executar("DELETE FROM itens_comanda WHERE id_item = ? "
                        + "AND id_comanda IN (SELECT id_comanda FROM comandas WHERE status = 'ABERTA')", id);

            } else if (opcao == 4) {
                pesquisarItens();

            } else if (opcao == 5) {
                int id = lerInt("Codigo do item: ");
                mostrar("SELECT * FROM itens_comanda WHERE id_item = ?", id);

            } else if (opcao == 6) {
                mostrar("SELECT * FROM itens_comanda ORDER BY id_item");

            } else if (opcao != 0) {
                System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    // Pesquisa itens por nome do produto e nome do cliente (junta 3 tabelas).
    private static void pesquisarItens() {
        String produto = ler("Parte do nome do produto (Enter para todos): ");
        String cliente = ler("Parte do nome do cliente (Enter para todos): ");
        String sql = "SELECT i.id_item, c.id_comanda, c.cliente, p.nome AS produto, i.quantidade, i.preco_unitario "
                + "FROM itens_comanda i "
                + "JOIN comandas c ON c.id_comanda = i.id_comanda "
                + "JOIN produtos p ON p.id_produto = i.id_produto "
                + "WHERE p.nome ILIKE ? AND c.cliente ILIKE ? ORDER BY i.id_item";
        mostrar(sql, "%" + produto + "%", "%" + cliente + "%");
    }

    // ---------------------------------------------------------------
    // CONSULTAS COM JUNCAO (JOIN) DE 2, 3 E 4 TABELAS
    // ---------------------------------------------------------------
    private static void menuConsultas() {
        int opcao;
        do {
            System.out.println("\n--- CONSULTAS ---");
            System.out.println("1 - Comandas de um atendente (2 tabelas)");
            System.out.println("2 - Itens de uma comanda com o total (3 tabelas)");
            System.out.println("3 - Comanda completa com atendente (4 tabelas)");
            System.out.println("4 - Listar todas as comandas com atendente e total (3 tabelas)");
            System.out.println("5 - Produtos mais vendidos (2 tabelas)");
            System.out.println("0 - Voltar");
            opcao = lerInt("Escolha: ");

            if (opcao == 1) {
                String nome = ler("Parte do nome do atendente: ");
                String sql = "SELECT u.id_usuario, u.nome AS atendente, c.id_comanda, c.cliente, c.mesa, c.status "
                        + "FROM usuarios u JOIN comandas c ON c.id_usuario = u.id_usuario "
                        + "WHERE u.nome ILIKE ? ORDER BY c.id_comanda";
                mostrar(sql, "%" + nome + "%");

            } else if (opcao == 2) {
                int id = lerInt("Codigo da comanda: ");
                mostrarItensDaComanda(id);
                mostrarTotal(id);

            } else if (opcao == 3) {
                int id = lerInt("Codigo da comanda: ");
                String sql = "SELECT c.id_comanda, c.cliente, c.mesa, c.status, u.nome AS atendente, "
                        + "p.nome AS produto, i.quantidade, i.preco_unitario, "
                        + "(i.quantidade * i.preco_unitario) AS subtotal "
                        + "FROM comandas c "
                        + "JOIN usuarios u ON u.id_usuario = c.id_usuario "
                        + "JOIN itens_comanda i ON i.id_comanda = c.id_comanda "
                        + "JOIN produtos p ON p.id_produto = i.id_produto "
                        + "WHERE c.id_comanda = ? ORDER BY i.id_item";
                mostrar(sql, id);

            } else if (opcao == 4) {
                // LEFT JOIN: comandas sem itens tambem aparecem (total 0).
                String sql = "SELECT c.id_comanda, c.cliente, c.mesa, c.status, u.nome AS atendente, "
                        + "COALESCE(SUM(i.quantidade * i.preco_unitario), 0) AS total "
                        + "FROM comandas c "
                        + "JOIN usuarios u ON u.id_usuario = c.id_usuario "
                        + "LEFT JOIN itens_comanda i ON i.id_comanda = c.id_comanda "
                        + "GROUP BY c.id_comanda, c.cliente, c.mesa, c.status, u.nome "
                        + "ORDER BY c.id_comanda";
                mostrar(sql);

            } else if (opcao == 5) {
                String sql = "SELECT p.id_produto, p.nome, SUM(i.quantidade) AS total_vendido "
                        + "FROM produtos p JOIN itens_comanda i ON i.id_produto = p.id_produto "
                        + "GROUP BY p.id_produto, p.nome ORDER BY total_vendido DESC";
                mostrar(sql);

            } else if (opcao != 0) {
                System.out.println("Opcao invalida.");
            }
        } while (opcao != 0);
    }

    private static void mostrarItensDaComanda(int idComanda) {
        String sql = "SELECT i.id_item, p.nome AS produto, i.quantidade, i.preco_unitario, "
                + "(i.quantidade * i.preco_unitario) AS subtotal "
                + "FROM itens_comanda i "
                + "JOIN produtos p ON p.id_produto = i.id_produto "
                + "JOIN comandas c ON c.id_comanda = i.id_comanda "
                + "WHERE c.id_comanda = ? ORDER BY i.id_item";
        mostrar(sql, idComanda);
    }

    // Mostra o total a pagar de uma comanda.
    private static void mostrarTotal(int idComanda) {
        mostrar("SELECT COALESCE(SUM(quantidade * preco_unitario), 0) AS total_a_pagar "
                + "FROM itens_comanda WHERE id_comanda = ?", idComanda);
    }

    // ---------------------------------------------------------------
    // TESTE DE CONEXAO
    // ---------------------------------------------------------------
    private static void testarConexao() {
        try {
            if (conexao.isValid(5)) {
                System.out.println("Conexao OK!");
                mostrar("SELECT NOW() AS hora_do_servidor");
            } else {
                System.out.println("A conexao com o banco esta fechada.");
            }
        } catch (SQLException erro) {
            System.out.println("Falha ao testar a conexao: " + erro.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // METODOS AUXILIARES (usados por todos os menus)
    // ---------------------------------------------------------------

    // Roda INSERT, UPDATE ou DELETE. Cada ? do SQL recebe um valor da lista, em ordem.
    private static void executar(String sql, Object... valores) {
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                comando.setObject(i + 1, valores[i]);
            }
            int linhas = comando.executeUpdate();
            if (linhas > 0) {
                System.out.println("Pronto! Operacao realizada.");
            } else {
                System.out.println("Nenhum registro foi alterado. Confira o codigo digitado "
                        + "(e se a comanda esta ABERTA).");
            }
        } catch (SQLException erro) {
            System.out.println("Nao foi possivel concluir: " + explicarErro(erro));
        }
    }

    // Roda um SELECT e mostra cada linha com o nome das colunas.
    private static void mostrar(String sql, Object... valores) {
        try (PreparedStatement consulta = conexao.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                consulta.setObject(i + 1, valores[i]);
            }
            ResultSet resultado = consulta.executeQuery();
            ResultSetMetaData colunas = resultado.getMetaData();
            int quantidadeLinhas = 0;

            while (resultado.next()) {
                quantidadeLinhas++;
                for (int i = 1; i <= colunas.getColumnCount(); i++) {
                    System.out.print(colunas.getColumnLabel(i) + ": " + resultado.getString(i) + " | ");
                }
                System.out.println();
            }
            if (quantidadeLinhas == 0) {
                System.out.println("Nenhum resultado encontrado.");
            }
            resultado.close();
        } catch (SQLException erro) {
            System.out.println("Nao foi possivel consultar: " + explicarErro(erro));
        }
    }

    // Traduz o codigo de erro do PostgreSQL para uma mensagem facil de entender.
    private static String explicarErro(SQLException erro) {
        String codigo = erro.getSQLState();
        if ("23503".equals(codigo)) {
            return "esse registro esta ligado a outra tabela, ou o codigo informado nao existe.";
        }
        if ("23505".equals(codigo)) {
            return "ja existe um registro com esse valor.";
        }
        if ("23514".equals(codigo)) {
            return "valor invalido (preco nao pode ser negativo; mesa e quantidade devem ser maiores que zero).";
        }
        if ("23502".equals(codigo)) {
            return "faltou preencher um campo obrigatorio.";
        }
        return erro.getMessage();
    }

    // Le um texto qualquer (pode ficar vazio).
    private static String ler(String pergunta) {
        System.out.print(pergunta);
        return teclado.nextLine().trim();
    }

    // Le um texto obrigatorio: repete a pergunta enquanto estiver vazio.
    private static String lerTexto(String pergunta) {
        String texto = ler(pergunta);
        while (texto.isEmpty()) {
            System.out.println("Este campo nao pode ficar vazio.");
            texto = ler(pergunta);
        }
        return texto;
    }

    // Le um numero inteiro: repete a pergunta enquanto nao for numero.
    private static int lerInt(String pergunta) {
        while (true) {
            try {
                return Integer.parseInt(ler(pergunta));
            } catch (NumberFormatException erro) {
                System.out.println("Digite um numero inteiro.");
            }
        }
    }

    // Le um preco. Aceita virgula ou ponto (8,50 ou 8.50).
    private static double lerPreco(String pergunta) {
        while (true) {
            try {
                return Double.parseDouble(ler(pergunta).replace(',', '.'));
            } catch (NumberFormatException erro) {
                System.out.println("Digite um preco, por exemplo 8,50.");
            }
        }
    }
}
