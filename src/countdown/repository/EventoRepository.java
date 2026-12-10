package countdown.repository;

import countdown.enums.CategoriaEvento;
import countdown.model.EventoTemporal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventoRepository {
    private final List<EventoTemporal> eventos = new ArrayList<>();
    private final Path arquivoCsv = Path.of("eventos.csv");
    private int proximoId = 1;

    public EventoRepository() {
        carregarDoArquivo();
    }

    public EventoTemporal adicionar(String titulo, LocalDateTime dataHora, CategoriaEvento categoria) {
        EventoTemporal novo = new EventoTemporal(proximoId++, titulo, dataHora, categoria);
        eventos.add(novo);
        salvarNoArquivo();
        return novo;
    }

    public List<EventoTemporal> listarOrdenadosPorData() {
        return eventos.stream()
                .sorted(Comparator.comparing(EventoTemporal::getDataHora))
                .toList();
    }

    public List<EventoTemporal> filtrarPorCategoria(CategoriaEvento categoria) {
        return eventos.stream()
                .filter(ev -> ev.getCategoria() == categoria)
                .sorted(Comparator.comparing(EventoTemporal::getDataHora))
                .toList();
    }

    public boolean removerPorId(int id) {
        boolean removido = eventos.removeIf(ev -> ev.getId().equals(id));
        if (removido) {
            salvarNoArquivo();
        }
        return removido;
    }

    private void carregarDoArquivo() {
        if (!Files.exists(arquivoCsv)) {
            adicionar("Início da jornada Java", LocalDateTime.of(2026, 3, 2, 8, 0), CategoriaEvento.PESSOAL);
            adicionar("Meta: Primeiras candidaturas Java Jr", LocalDateTime.of(2026, 12, 30, 11, 0), CategoriaEvento.PESSOAL);
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(arquivoCsv, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) continue;

                String[] partes = linha.split(";");
                int id = Integer.parseInt(partes[0]);
                String titulo = partes[1];
                LocalDateTime dataHora = LocalDateTime.parse(partes[2]);
                CategoriaEvento categoria = CategoriaEvento.valueOf(partes[3]);

                eventos.add(new EventoTemporal(id, titulo, dataHora, categoria));
                if (id >= proximoId) {
                    proximoId = id + 1;
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Aviso: falha ao ler eventos.csv (" + e.getMessage() + ")");
        }
    }

    private void salvarNoArquivo() {
        try (BufferedWriter writer = Files.newBufferedWriter(arquivoCsv, StandardCharsets.UTF_8)) {
            for (EventoTemporal ev : eventos) {
                String tituloLimpo = ev.getTitulo().replace(";", ",");
                writer.write(ev.getId() + ";" + tituloLimpo + ";" + ev.getDataHora() + ";" + ev.getCategoria());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar eventos.csv: " + e.getMessage());
        }
    }
}
