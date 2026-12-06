package countdown.repository;

import countdown.enums.CategoriaEvento;
import countdown.model.EventoTemporal;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EventoRepository {
    private final List<EventoTemporal> eventos = new ArrayList<>();
    private int proximoId = 1;

    public EventoTemporal adicionar(String titulo, LocalDateTime dataHora, CategoriaEvento categoria) {
        EventoTemporal novo = new EventoTemporal(proximoId++, titulo, dataHora, categoria);
        eventos.add(novo);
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
        return eventos.removeIf(ev -> ev.getId().equals(id));
    }
}
