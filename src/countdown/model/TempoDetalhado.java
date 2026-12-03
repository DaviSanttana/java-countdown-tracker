package countdown.model;

public record TempoDetalhado(long dias, long horas, long minutos, long segundos, boolean jaPassou) {
    public String formatar(){
        String prefixo = jaPassou ? "Passaram-se" : "Faltam";
        return String.format("%s %d dias, %02d horas, %02d minutos e %02d segundos",
                prefixo, dias, horas, minutos, segundos);
    }
}
