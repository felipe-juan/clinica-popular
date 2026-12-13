package clinicapopular.negocio;

import clinicapopular.dados.Paciente;
import clinicapopular.dados.Prioridade;
import java.time.LocalDateTime;

public final class DadosExemplo {
    private DadosExemplo() {
    }

    public static void carregar(Clinica clinica) {
        if (clinica.totalPacientes() > 0) {
            throw new RegraNegocioException("Os dados de exemplo só podem ser carregados com o sistema vazio.");
        }
        LocalDateTime agora = LocalDateTime.now();
        Paciente maria = clinica.cadastrarPaciente("Maria Aparecida Silva", "123.456.789-09", 45, "(71) 99123-4567");
        Paciente joao = clinica.cadastrarPaciente("João Carlos Oliveira", "234.567.890-92", 62, "(71) 98234-5678");
        Paciente ana = clinica.cadastrarPaciente("Ana Paula Ferreira", "987.654.321-00", 31, "(71) 97345-6789");
        clinica.cadastrarPaciente("Carlos Eduardo Souza", "345.111.222-10", 38, "(71) 99888-7766");
        clinica.gerarSenha(maria, Prioridade.URGENTE, agora.minusMinutes(18));
        clinica.gerarSenha(joao, Prioridade.PRIORITARIO, agora.minusMinutes(12));
        clinica.gerarSenha(ana, Prioridade.NORMAL, agora.minusMinutes(5));
    }
}
