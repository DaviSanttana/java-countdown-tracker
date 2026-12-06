package countdown.application;

import countdown.enums.CategoriaEvento;
import countdown.exception.DataInvalidaException;
import countdown.model.EventoTemporal;
import countdown.model.TempoDetalhado;
import countdown.repository.EventoRepository;
import countdown.service.CalculadoraTempoService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Program {
    public static void main(String[] args) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        CalculadoraTempoService service = new CalculadoraTempoService();
        List<EventoTemporal> eventos = new ArrayList<>();
        EventoRepository repository = new EventoRepository();

        repository.adicionar("Início da jornada Java", LocalDateTime.of(2026, 3, 2, 8, 0), CategoriaEvento.CARREIRA);
        repository.adicionar("Meta: Primeiras candidaturas Java Jr", LocalDateTime.of(2026, 12, 30, 10, 0), CategoriaEvento.CARREIRA);

        try (Scanner sc = new Scanner(System.in)) {
            int opcao = -1;

            while (opcao != 0) {
                System.out.println("\n=== COUNTDOWN TRACKER ===");
                System.out.println("1 - Cadastrar novo marco temporal");
                System.out.println("2 - Listar todos os marcos (ordenados por data)");
                System.out.println("3 - Filtrar marcos por categoria");
                System.out.println("4 - Remover marco por ID");
                System.out.println("0 - Sair");
                System.out.print("Escolha uma opção: ");

                try {
                    opcao = Integer.parseInt(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Digite apenas o número da opção.");
                    continue;
                }

                switch (opcao) {
                    case 1 -> {
                        try {
                            System.out.print("Título do marco: ");
                            String titulo = sc.nextLine();

                            System.out.print("Data e hora (dd/MM/yyyy HH:mm): ");
                            LocalDateTime dataHora = LocalDateTime.parse(sc.nextLine().trim(), fmt);

                            System.out.print("Categoria (ESTUDO, CARREIRA, PROJETO, PESSOAL): ");
                            CategoriaEvento categoria = CategoriaEvento.valueOf(sc.nextLine().trim().toUpperCase());

                            repository.adicionar(titulo, dataHora, categoria);
                            System.out.println("Marco cadastrado com sucesso!");
                        } catch (DateTimeParseException e) {
                            System.out.println("Data inválida. Use o formato dd/MM/yyyy HH:mm (ex: 25/12/2026 18:00).");
                        } catch (IllegalArgumentException e) {
                            System.out.println("Categoria inválida. Escolha entre: ESTUDO, CARREIRA, PROJETO ou PESSOAL.");
                        } catch (DataInvalidaException e) {
                            System.out.println("Erro de validação: " + e.getMessage());
                        }
                    }
                    case 2 -> {
                        LocalDateTime agora = LocalDateTime.now();
                        List<EventoTemporal> lista = repository.listarOrdenadosPorData();
                        if (lista.isEmpty()) {
                            System.out.println("Nenhum marco cadastrado.");
                        } else {
                            System.out.println("\n--- Marcos Cadastrados ---");
                            lista.forEach(ev -> exibirEvento(ev, service, agora, fmt));
                        }
                    }
                    case 3 -> {
                        System.out.print("Qual categoria deseja filtrar? (ESTUDO, CARREIRA, PROJETO, PESSOAL): ");
                        try {
                            CategoriaEvento filtro = CategoriaEvento.valueOf(sc.nextLine().trim().toUpperCase());
                            LocalDateTime agora = LocalDateTime.now();
                            List<EventoTemporal> filtrados = repository.filtrarPorCategoria(filtro);

                            if (filtrados.isEmpty()) {
                                System.out.println("Nenhum marco encontrado nessa categoria.");
                            } else {
                                filtrados.forEach(ev -> exibirEvento(ev, service, agora, fmt));
                            }
                        } catch (IllegalArgumentException e) {
                            System.out.println("Categoria inválida.");
                        }
                    }
                    case 4 -> {
                        System.out.print("Digite o ID do marco para remover: ");
                        try {
                            int id = Integer.parseInt(sc.nextLine().trim());
                            boolean removido = repository.removerPorId(id);
                            if (removido) {
                                System.out.println("Marco #" + id + " removido com sucesso!");
                            } else {
                                System.out.println("Nenhum marco encontrado com o ID #" + id + ".");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("ID inválido. Digite apenas números.");
                        }
                    }
                    case 0 -> System.out.println("Encerrando Countdown Tracker...");
                    default -> System.out.println("Opção inválida.");
                }
            }
        }
    }

    private static void exibirEvento(EventoTemporal evento, CalculadoraTempoService service,
                                     LocalDateTime agora, DateTimeFormatter fmt) {
        TempoDetalhado tempo = service.calcularDiferenca(evento, agora);
        System.out.printf("#%d [%s] %s (%s) -> %s%n",
                evento.getId(),
                evento.getCategoria(),
                evento.getTitulo(),
                evento.getDataHora().format(fmt),
                tempo.formatar());
    }
}
