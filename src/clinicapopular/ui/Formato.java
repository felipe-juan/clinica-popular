package clinicapopular.ui;

import clinicapopular.dados.Paciente;
import clinicapopular.dados.Senha;
import java.time.format.DateTimeFormatter;

public final class Formato {
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private Formato() {
    }

    public static String anos(Paciente paciente) {
        return paciente.getIdade() == 1 ? "1 ano" : paciente.getIdade() + " anos";
    }

    public static String espera(Senha senha) {
        int minutos = senha.minutosDeEspera();
        if (minutos < 1) {
            return "agora";
        }
        if (minutos < 60) {
            return minutos + " min";
        }
        return (minutos / 60) + "h" + String.format("%02d", minutos % 60);
    }

    public static String tempoChegada(Senha senha) {
        int minutos = senha.minutosDeEspera();
        return minutos < 1 ? "chegou agora" : "chegou há " + espera(senha);
    }

    public static String inicial(Paciente paciente) {
        return paciente.getNome().substring(0, 1).toUpperCase();
    }
}
