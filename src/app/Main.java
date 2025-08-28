package app;

import modelo.Usuario;
import modelo.Evento;
import utilitario.EventoDAO;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Main {

    //boolean valido = false;
    //private static Usuario usuario;
    private static List<Usuario> usuarios = new ArrayList<>(); //lista de usuarios
    private static List<Evento> eventos = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in); //para ler o que foi digitado
    private static Usuario usuario; //usuario usado no momento

    public static void main(String[] args) {
        eventos = EventoDAO.carregar();

        System.out.println("===> CADASTRO DE USUÁRIO <===");
        System.out.print("Username: ");
        String username = sc.nextLine(); //pega tudo que foi digitado

        boolean existe = false;

        for (Usuario u : usuarios) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                existe = true;
                usuario = u; //marca o usuario atual, que ja existe, como ativo
                break;
            }
        }

        if (existe) {
            System.out.println("Usuário já existe! :)\n\n");
        } else {
            System.out.print("Nome: ");
            String nomeUsuario = sc.nextLine();
            System.out.print("Email: ");
            String email = sc.nextLine();
            System.out.print("Telefone: ");
            String telefone = sc.nextLine();
            usuario = new Usuario(username, nomeUsuario, email, telefone); //salva novo usuario como atibvo
            usuarios.add(usuario);
            System.out.print("Show de bola! Usuário cadastrado :)\n\n");
        }


        int cad = -1;
        while (cad != 1 ) {
            System.out.print("Cadastrar um novo evento? 1- Sim 2- Não ");
            String cad1 = sc.nextLine().trim();
            switch (cad1) {
                case "1" -> cadastrarUmEvento(sc);
                case "2" -> mostrarMenu();
                default -> System.out.println("Opção inválida.");
            }

        }


    } // fecha o main(String[] args)

    private static void mostrarMenu() {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("1 - Cadastrar um evento");
            System.out.println("2 - Participar de um evento");
            System.out.println("3 - Cancelar participação");
            System.out.println("4 - Meus eventos confirmados");
            System.out.println("0 - Sair");
            System.out.print("Escolha: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1" -> cadastrarUmEvento(sc);
                case "2" -> confirmarPresenca(sc);
                case "3" -> cancelarParticipacao(sc);
                case "4" -> listarEventosDoUsuario(usuario);
                case "0" -> {
                    // salvar e sair
                    EventoDAO.salvar(eventos);
                    System.out.println("Até mais!");
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    } //fecha mostraMenu

    private static void cadastrarUmEvento(Scanner sc) {
            System.out.println("\n\n===> CADASTRO DE EVENTO <===");
            System.out.print("Nome do evento: ");
            String nomeEvento = sc.nextLine();
            System.out.print("Endereco do evento: ");
            String endereco = sc.nextLine();
            System.out.print("Categorias do evento: \n");

            Evento.Categoria[] c = Evento.Categoria.values();
            for (int i = 0; i < c.length; i++) {
                System.out.println((i + 1) + ". " + c[i]);
            }
            //String categoria = sc.nextLine();
            // do { int opcao = sc.nextInt();} while (opcao >0 && opcao <4); ERRO
            int opcao;
            do {
                System.out.print("Digite o número da categoria do evento: ");
                opcao = sc.nextInt();
                sc.nextLine(); // ignora a quebra de linha
            } while (opcao < 1 || opcao > c.length);

            Evento.Categoria categoria = c[opcao - 1];
            System.out.print("Descrição do evento: ");
            String descricao = sc.nextLine();
            System.out.print("Digite a data do evento (dd/MM/yyyy): ");
            String dataStr = sc.nextLine();
            System.out.print("Digite a hora do evento (HH:mm): ");
            String horaStr = sc.nextLine();

            DateTimeFormatter fmtData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            DateTimeFormatter fmtHora = DateTimeFormatter.ofPattern("HH:mm");

            LocalDateTime horario;
            try {
                DateTimeFormatter fmt1 = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                horario = LocalDateTime.parse(dataStr + " " + horaStr, fmt1);
            } catch (Exception e) {
                DateTimeFormatter fmt2 = DateTimeFormatter.ofPattern("dd/MM/yy HH:mm");
                horario = LocalDateTime.parse(dataStr + " " + horaStr, fmt2);
            }


            Evento evento = new Evento(nomeEvento, endereco, categoria, horario, descricao);
            eventos.add(evento);

            EventoDAO.salvar(eventos);

            System.out.println("\nEvento cadastrado com sucesso:\n");
            System.out.println(evento + "\n\n-----------");
            mostrarMenu();
        } // fecha cadastrarEvento


        private static void listarEventos () {
            System.out.println("\n=== LISTA DE EVENTOS (cronológica) ===");
            if (eventos.isEmpty()) {
                System.out.println("Nenhum evento cadastrado.");
                return;
            }
            eventos.sort(Comparator.comparing(Evento::getHorario));
            for (int i = 0; i < eventos.size(); i++) {
                System.out.println((i + 1) + " - " + eventos.get(i));
            }
            System.out.println("\n-----------");
        } //fecha listarEventos



    private static boolean usuarioTemEvento(Usuario usuario) {
        for (Evento evento : eventos) {
            if (evento.getParticipantes().contains(usuario)) {
                return true;
            }
        }
        return false;
    }

    private static void listarEventosDoUsuario(Usuario usuario) {
        List<Evento> eventosDoUsuario = new ArrayList<>();

        for (Evento evento : eventos) {
            if (evento.getParticipantes().contains(usuario)) {
                eventosDoUsuario.add(evento);
            }
        }

        if (eventosDoUsuario.isEmpty()) {
            System.out.println("Você ainda não confirmou presença em nenhum evento.");
        } else {
            System.out.println("\n=== EVENTOS DE " + usuario.getNome() + ":");
            for (Evento e : eventosDoUsuario) {
                System.out.println("\n- " + e.getNome() + " em " + e.getHorario()); //opcao FEIA
                //System.out.println((i + 1) + " - " + eventos.get(i));
            }
        }
    }


        private static void confirmarPresenca(Scanner sc){
            if (eventos.isEmpty()) {
                System.out.println("Não há eventos para participar.");
                return;
            }
            listarEventos();

            System.out.print("Digite o número do evento que deseja participar: ");
            int indice = Integer.parseInt(sc.nextLine()) - 1;

            List<Evento> ordenados = eventos.stream()
                    .sorted(Comparator.comparing(Evento::getHorario))
                    .toList();

            if (indice >= 0 && indice < ordenados.size()) {
                Evento evento = ordenados.get(indice);
                evento.confirmarPresenca(usuario); //acessa Evento.java
                System.out.println("Você agora está participando do evento!\n\n");
            } else {
                System.out.println("Número inválido.");
            }
        } //fecha confirmarPresenca

    private static void cancelarParticipacao(Scanner sc) {
        if (eventos.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        } else {
            listarEventosDoUsuario(usuario);
        }

        System.out.print("Digite o número do evento para cancelar a participação: ");
        int indice = Integer.parseInt(sc.nextLine()) - 1;

        List<Evento> ordenados = eventos.stream()
                .sorted(Comparator.comparing(Evento::getHorario))
                .toList();

        if (indice >= 0 && indice < ordenados.size()) {
            Evento evento = ordenados.get(indice);
            evento.cancelarPresenca(usuario);
            System.out.println("Sua participação foi cancelada.");
        } else {
            System.out.println("Número inválido.");
        }
    }


}


