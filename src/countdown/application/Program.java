package countdown.application;

import countdown.enums.CategoriaEvento;
import countdown.exception.DataInvalidaException;
import countdown.model.EventoTemporal;
import countdown.model.TempoDetalhado;
import countdown.repository.EventoRepository;
import countdown.service.CalculadoraTempoService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Program {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

         static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        EventoRepository repository = new EventoRepository();

        int opcao = -1;
        while (opcao != 0) {
            exibirMenu();
            try {
                opcao = Integer.parseInt(sc.nextLine().trim());

                switch (opcao) {
                    case 1 -> listarEventos(repository.listarOrdenadosPorData());
                    case 2 -> filtrarPorCategoria(sc, repository);
                    case 3 -> cadastrarEvento(sc, repository);
                    case 4 -> removerEvento(sc, repository);
                    case 0 -> System.out.println("Encerrando Countdown Tracker...");
                    default -> System.out.println("Opção inválida. Escolha entre 0 e 4.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida: digite apenas o número da opção.");
            }
        }

        sc.close();
    }

    private static void exibirMenu() {
        System.out.println("\n=== COUNTDOWN TRACKER ===");
        System.out.println("1 - Listar todos os marcos (ordenados por data)");
        System.out.println("2 - Filtrar marcos por categoria");
        System.out.println("3 - Cadastrar novo marco");
        System.out.println("4 - Remover marco por ID");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void listarEventos(List<EventoTemporal> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum marco encontrado.");
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        System.out.println("\n--- Marcos Temporais ---");
        for (EventoTemporal ev : lista) {
            Duration duracao = Duration.between(agora, ev.getDataHora());
            long dias = Math.abs(duracao.toDays());
            long horas = Math.abs(duracao.toHoursPart());
            String status = ev.isPassado(agora)
                    ? String.format("Passou há %d dia(s) e %d hora(s)", dias, horas)
                    : String.format("Faltam %d dia(s) e %d hora(s)", dias, horas);

            System.out.printf("#%d | [%s] %s | Data: %s | %s%n",
                    ev.getId(),
                    ev.getCategoria(),
                    ev.getTitulo(),
                    ev.getDataHora().format(FORMATTER),
                    status);
        }
    }

    private static void filtrarPorCategoria(Scanner sc, EventoRepository repository) {
        System.out.print("Categorias disponíveis: ");
        for (CategoriaEvento cat : CategoriaEvento.values()) {
            System.out.print(cat + " ");
        }
        System.out.print("\nDigite a categoria: ");

        try {
            CategoriaEvento categoria = CategoriaEvento.valueOf(sc.nextLine().trim().toUpperCase());
            listarEventos(repository.filtrarPorCategoria(categoria));
        } catch (IllegalArgumentException e) {
            System.out.println("Categoria inválida. Verifique o nome exato e tente novamente.");
        }
    }

    private static void cadastrarEvento(Scanner sc, EventoRepository repository) {
        try {
            System.out.print("Título do marco: ");
            String titulo = sc.nextLine();

            System.out.print("Data e hora (dd/MM/yyyy HH:mm): ");
            LocalDateTime dataHora = LocalDateTime.parse(sc.nextLine().trim(), FORMATTER);

            System.out.print("Categoria: ");
            CategoriaEvento categoria = CategoriaEvento.valueOf(sc.nextLine().trim().toUpperCase());

            EventoTemporal criado = repository.adicionar(titulo, dataHora, categoria);
            System.out.println("Marco #" + criado.getId() + " salvo com sucesso em eventos.csv!");
        } catch (DateTimeParseException e) {
            System.out.println("Formato de data inválido. Use exatamente dd/MM/yyyy HH:mm (ex: 30/12/2026 11:00).");
        } catch (DataInvalidaException e) {
            System.out.println("Dados inválidos: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Categoria inválida. Verifique o nome exato e tente novamente.");
        }
    }

    private static void removerEvento(Scanner sc, EventoRepository repository) {
        try {
            System.out.print("Digite o ID do marco para remover: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            if (repository.removerPorId(id)) {
                System.out.println("Marco #" + id + " removido e arquivo atualizado.");
            } else {
                System.out.println("Nenhum marco encontrado com o ID #" + id + ".");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID inválido: informe um número inteiro.");
        }
    }
}
