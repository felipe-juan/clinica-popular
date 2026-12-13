package clinicapopular.dados;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Senha {
    public static final String AGUARDANDO = "AGUARDANDO";
    public static final String EM_ATENDIMENTO = "EM ATENDIMENTO";
    public static final String FINALIZADO = "FINALIZADO";

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private int numero;
    private Paciente paciente;
    private Prioridade prioridade;
    private LocalDateTime chegada;
    private LocalDateTime finalizadoEm;
    private String status;

    public Senha(int numero, Paciente paciente, Prioridade prioridade, LocalDateTime chegada) {
        this.numero = numero;
        this.paciente = paciente;
        this.prioridade = prioridade;
        this.chegada = chegada;
        this.status = AGUARDANDO;
    }

    public int getNumero() {
        return numero;
    }

    public String getCodigo() {
        return String.format("A%03d", numero);
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public LocalDateTime getChegada() {
        return chegada;
    }

    public String getHoraChegada() {
        return chegada.format(FORMATO_HORA);
    }

    public LocalDateTime getFinalizadoEm() {
        return finalizadoEm;
    }

    public void setFinalizadoEm(LocalDateTime finalizadoEm) {
        this.finalizadoEm = finalizadoEm;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int minutosDeEspera() {
        long minutos = Duration.between(chegada, LocalDateTime.now()).toMinutes();
        return minutos < 0 ? 0 : (int) minutos;
    }

    public String toString() {
        return "Senha " + getCodigo() + " - " + paciente.getNome() + " - Prioridade: " + prioridade
                + " - Chegada: " + getHoraChegada() + " - Status: " + status;
    }
}
