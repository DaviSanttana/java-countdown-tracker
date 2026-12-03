package countdown.service;

import countdown.model.EventoTemporal;
import countdown.model.TempoDetalhado;

import java.time.Duration;
import java.time.LocalDateTime;

public class CalculadoraTempoService {
    public TempoDetalhado calcularDiferenca(EventoTemporal evento, LocalDateTime agora) {
        boolean jaPassou = evento.isPassado(agora);

        Duration duracao = jaPassou
                ? Duration.between(evento.getDataHora(), agora)
                : Duration.between(agora, evento.getDataHora());

        long dias = duracao.toDays();
        long horas = duracao.toHoursPart();
        long minutos = duracao.toMinutesPart();
        long segundos = duracao.toSecondsPart();

        return new TempoDetalhado(dias, horas, minutos, segundos, jaPassou);
    }
}
