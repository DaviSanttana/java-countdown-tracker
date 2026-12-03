package countdown.model;

import countdown.exception.DataInvalidaException;
import countdown.enums.CategoriaEvento;
import java.time.LocalDateTime;

public class EventoTemporal {
    private final Integer id;
    private String titulo;
    private LocalDateTime dataHora;
    private CategoriaEvento categoria;

    public EventoTemporal(Integer id, String titulo, LocalDateTime dataHora, CategoriaEvento categoria) {
        if (titulo == null || titulo.isBlank()) {
            throw new DataInvalidaException("O título do evento não pode ser vazio.");
        }
        if (dataHora == null) {
            throw new DataInvalidaException("A data e hora do evento são obrigatórias.");
        }
        this.id = id;
        this.titulo = titulo.trim();
        this.dataHora = dataHora;
        this.categoria = (categoria != null) ? categoria : CategoriaEvento.PESSOAL;
    }

    public boolean isPassado(LocalDateTime referencia) {
        return dataHora.isBefore(referencia);
    }

    public Integer getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new DataInvalidaException("O título do evento não pode ser vazio.");
        }
        this.titulo = titulo.trim();
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new DataInvalidaException("A data e hora do evento são obrigatórias.");
        }
        this.dataHora = dataHora;
    }

    public CategoriaEvento getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaEvento categoria) {
        this.categoria = categoria;
    }
}
