package sptech.example;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private final Scanner scanner = new Scanner(System.in);
    private final UniversoDAO universoDAO = new UniversoDAO();
    private final PersonagemDAO personagemDAO = new PersonagemDAO();

    public void iniciar() {
        System.out.println("ARANHAVERSO - Sistema de Gerenciamento");
        boolean executando = true;
        while (executando) {
            mostrarMenu();
            int opcao = lerInteiro("Escolha uma opção: ");
            try {
                switch (opcao) {
                    case 1 -> cadastrarUniverso();
                    case 2 -> listarUniversos();
                    case 3 -> editarUniverso();
                    case 4 -> excluirUniverso();
                    case 5 -> cadastrarHeroi();
                    case 6 -> cadastrarVilao();
                    case 7 -> listarPersonagens(personagemDAO.listarTodos());
                    case 8 -> buscarPersonagemPorNome();
                    case 9 -> listarPersonagensPorUniverso();
                    case 10 -> editarPersonagem();
                    case 11 -> excluirPersonagem();
                    case 12 -> buscarPersonagemPorId();
                    case 0 -> {
                        executando = false;
                        System.out.println("Até a próxima!");
                    }
                    default -> System.out.println("Opção inválida. Tente novamente.");
                }
            } catch (SQLException e) {
                System.out.println("Não foi possível concluir a operação: " + e.getMessage());
                if (e.getMessage() != null && e.getMessage().toLowerCase().contains("duplicate")) {
                    System.out.println("Verifique se o código do universo já está cadastrado.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Valor inválido: " + e.getMessage());
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("\n--------------- MENU ---------------");
        System.out.println("1 - Cadastrar universo");
        System.out.println("2 - Listar universos");
        System.out.println("3 - Editar universo");
        System.out.println("4 - Excluir universo");
        System.out.println("5 - Cadastrar herói-aranha");
        System.out.println("6 - Cadastrar vilão");
        System.out.println("7 - Listar todos os personagens");
        System.out.println("8 - Buscar personagem pelo nome");
        System.out.println("9 - Listar personagens por universo");
        System.out.println("10 - Editar personagem");
        System.out.println("11 - Excluir personagem");
        System.out.println("12 - Buscar personagem por ID");
        System.out.println("0 - Sair");
        System.out.println("------------------------------------");
    }

    private void cadastrarUniverso() throws SQLException {
        System.out.println("\nCADASTRO DE UNIVERSO");
        String nome = lerObrigatorio("Nome: ");
        String codigo = lerObrigatorio("Código: ");
        String descricao = lerTexto("Descrição (opcional): ");
        universoDAO.cadastrar(new Universo(nome, codigo, descricao.isBlank() ? null : descricao));
        System.out.println("Universo cadastrado com sucesso!");
    }

    private void listarUniversos() throws SQLException {
        List<Universo> universos = universoDAO.listarTodos();
        if (universos.isEmpty()) System.out.println("Nenhum universo cadastrado.");
        else universos.forEach(System.out::println);
    }

    private void editarUniverso() throws SQLException {
        int id = lerInteiro("ID do universo que deseja editar: ");
        Universo universo = universoDAO.buscarPorId(id);
        if (universo == null) {
            System.out.println("Universo não encontrado.");
            return;
        }
        System.out.println("Deixe em branco para manter o valor atual.");
        String nome = lerTexto("Nome [" + universo.getNome() + "]: ");
        String codigo = lerTexto("Código [" + universo.getCodigo() + "]: ");
        String descricao = lerTexto("Descrição [" + valor(universo.getDescricao()) + "]: ");
        if (!nome.isBlank()) universo.setNome(nome);
        if (!codigo.isBlank()) universo.setCodigo(codigo);
        if (!descricao.isBlank()) universo.setDescricao(descricao);
        universoDAO.atualizar(universo);
        System.out.println("Universo atualizado!");
    }

    private void excluirUniverso() throws SQLException {
        int id = lerInteiro("ID do universo que deseja excluir: ");
        Universo universo = universoDAO.buscarPorId(id);
        if (universo == null) {
            System.out.println("Universo não encontrado.");
            return;
        }
        if (universoDAO.possuiPersonagens(id)) {
            System.out.println("Exclusão impedida: existem personagens neste universo.");
            System.out.println("Exclua ou transfira os personagens antes de excluir o universo.");
            return;
        }
        if (confirmar("Confirma a exclusão de " + universo.getNome() + "? (S/N): ")) {
            universoDAO.excluir(id);
            System.out.println("Universo excluído.");
        } else System.out.println("Exclusão cancelada.");
    }

    private void cadastrarHeroi() throws SQLException {
        System.out.println("\nCADASTRO DE HERÓI-ARANHA");
        String nome = lerObrigatorio("Nome: ");
        String codinome = lerObrigatorio("Codinome: ");
        int idade = lerIdade();
        String habilidade = lerObrigatorio("Habilidade especial: ");
        Universo universo = selecionarUniverso();
        if (universo == null) return;
        String equipe = lerObrigatorio("Equipe: ");
        personagemDAO.cadastrar(new HeroiAranha(nome, codinome, idade, habilidade, universo, equipe));
        System.out.println("Herói cadastrado com sucesso!");
    }

    private void cadastrarVilao() throws SQLException {
        System.out.println("\nCADASTRO DE VILÃO");
        String nome = lerObrigatorio("Nome: ");
        String codinome = lerObrigatorio("Codinome: ");
        int idade = lerIdade();
        String habilidade = lerObrigatorio("Habilidade especial: ");
        Universo universo = selecionarUniverso();
        if (universo == null) return;
        NivelAmeaca nivel = selecionarNivelAmeaca();
        String objetivo = lerObrigatorio("Objetivo: ");
        personagemDAO.cadastrar(new Vilao(nome, codinome, idade, habilidade, universo, nivel, objetivo));
        System.out.println("Vilão cadastrado com sucesso!");
    }

    private Universo selecionarUniverso() throws SQLException {
        List<Universo> universos = universoDAO.listarTodos();
        if (universos.isEmpty()) {
            System.out.println("Cadastre um universo antes de cadastrar personagens.");
            return null;
        }
        System.out.println("Universos disponíveis:");
        universos.forEach(System.out::println);
        int id = lerInteiro("ID do universo: ");
        Universo universo = universoDAO.buscarPorId(id);
        if (universo == null) System.out.println("Esse universo não existe.");
        return universo;
    }

    private void buscarPersonagemPorNome() throws SQLException {
        String nome = lerObrigatorio("Digite o nome (ou parte dele): ");
        listarPersonagens(personagemDAO.buscarPorNome(nome));
    }

    private void buscarPersonagemPorId() throws SQLException {
        int id = lerInteiro("ID do personagem: ");
        Personagem personagem = personagemDAO.buscarPorId(id);
        if (personagem == null) System.out.println("Personagem não encontrado.");
        else personagem.exibirInformacoes();
    }

    private void listarPersonagensPorUniverso() throws SQLException {
        List<Universo> universos = universoDAO.listarTodos();
        if (universos.isEmpty()) {
            System.out.println("Nenhum universo cadastrado.");
            return;
        }
        universos.forEach(System.out::println);
        int id = lerInteiro("ID do universo: ");
        if (universoDAO.buscarPorId(id) == null) {
            System.out.println("Universo não encontrado.");
            return;
        }
        listarPersonagens(personagemDAO.listarPorUniverso(id));
    }

    private void listarPersonagens(List<Personagem> personagens) {
        if (personagens.isEmpty()) {
            System.out.println("Nenhum personagem encontrado.");
            return;
        }
        for (Personagem personagem : personagens) personagem.exibirInformacoes();
    }

    private void editarPersonagem() throws SQLException {
        int id = lerInteiro("ID do personagem que deseja editar: ");
        Personagem personagem = personagemDAO.buscarPorId(id);
        if (personagem == null) {
            System.out.println("Personagem não encontrado.");
            return;
        }
        System.out.println("Deixe em branco para manter o valor atual.");
        String nome = lerTexto("Nome [" + personagem.getNome() + "]: ");
        String codinome = lerTexto("Codinome [" + personagem.getCodinome() + "]: ");
        String idadeTexto = lerTexto("Idade [" + personagem.getIdade() + "]: ");
        String habilidade = lerTexto("Habilidade especial [" + personagem.getHabilidadeEspecial() + "]: ");
        if (!nome.isBlank()) personagem.setNome(nome);
        if (!codinome.isBlank()) personagem.setCodinome(codinome);
        if (!idadeTexto.isBlank()) {
            try {
                int idade = Integer.parseInt(idadeTexto);
                if (idade <= 0) throw new NumberFormatException();
                personagem.setIdade(idade);
            } catch (NumberFormatException e) {
                System.out.println("Idade inválida. Mantendo a idade anterior.");
            }
        }
        if (!habilidade.isBlank()) personagem.setHabilidadeEspecial(habilidade);

        String trocarUniverso = lerTexto("Deseja alterar o universo? (S/N): ");
        if (trocarUniverso.equalsIgnoreCase("S")) {
            Universo novoUniverso = selecionarUniverso();
            if (novoUniverso != null) personagem.setUniverso(novoUniverso);
        }

        if (personagem instanceof HeroiAranha heroi) {
            String equipe = lerTexto("Equipe [" + heroi.getEquipe() + "]: ");
            if (!equipe.isBlank()) heroi.setEquipe(equipe);
        } else if (personagem instanceof Vilao vilao) {
            String alterarNivel = lerTexto("Alterar nível de ameaça? (S/N): ");
            if (alterarNivel.equalsIgnoreCase("S")) vilao.setNivelAmeaca(selecionarNivelAmeaca());
            String objetivo = lerTexto("Objetivo [" + vilao.getObjetivo() + "]: ");
            if (!objetivo.isBlank()) vilao.setObjetivo(objetivo);
        }
        personagemDAO.atualizar(personagem);
        System.out.println("Personagem atualizado!");
    }

    private void excluirPersonagem() throws SQLException {
        int id = lerInteiro("ID do personagem que deseja excluir: ");
        Personagem personagem = personagemDAO.buscarPorId(id);
        if (personagem == null) {
            System.out.println("Personagem não encontrado.");
            return;
        }
        personagem.exibirInformacoes();
        if (confirmar("Confirma a exclusão deste personagem? (S/N): ")) {
            personagemDAO.excluir(id);
            System.out.println("Personagem excluído.");
        } else System.out.println("Exclusão cancelada.");
    }

    private NivelAmeaca selecionarNivelAmeaca() {
        NivelAmeaca[] niveis = NivelAmeaca.values();
        System.out.println("Nível de ameaça:");
        for (int i = 0; i < niveis.length; i++) System.out.println((i + 1) + " - " + niveis[i]);
        while (true) {
            int opcao = lerInteiro("Escolha: ");
            if (opcao >= 1 && opcao <= niveis.length) return niveis[opcao - 1];
            System.out.println("Nível inválido.");
        }
    }

    private int lerIdade() {
        while (true) {
            int idade = lerInteiro("Idade: ");
            if (idade > 0) return idade;
            System.out.println("A idade deve ser maior que zero.");
        }
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine();
            try {
                return Integer.parseInt(entrada.trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private String lerObrigatorio(String mensagem) {
        while (true) {
            String valor = lerTexto(mensagem);
            if (!valor.isBlank()) return valor;
            System.out.println("Este campo é obrigatório.");
        }
    }

    private boolean confirmar(String mensagem) {
        return lerTexto(mensagem).equalsIgnoreCase("S");
    }

    private String valor(String texto) {
        return texto == null ? "" : texto;
    }
}