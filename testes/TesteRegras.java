import clinicapopular.dados.Paciente;
import clinicapopular.dados.Prioridade;
import clinicapopular.dados.Senha;
import clinicapopular.negocio.Clinica;
import clinicapopular.negocio.DadosExemplo;
import clinicapopular.negocio.RegraNegocioException;
import java.time.LocalDateTime;
import java.util.List;

public class TesteRegras {
    static int total = 0;
    static int falhas = 0;

    static void verificar(String descricao, boolean condicao) {
        total++;
        if (!condicao) {
            falhas++;
            System.out.println("FALHOU: " + descricao);
        } else {
            System.out.println("ok:     " + descricao);
        }
    }

    static boolean lancaExcecao(Runnable acao) {
        try {
            acao.run();
            return false;
        } catch (RegraNegocioException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        Clinica c = new Clinica();
        Paciente ana = c.cadastrarPaciente("Ana Paula Ferreira", "98765432100", 31, "71973456789");
        verificar("cadastro formata o CPF", ana.getCpf().equals("987.654.321-00"));
        verificar("cadastro formata o telefone", ana.getTelefone().equals("(71) 97345-6789"));
        verificar("busca por CPF com ou sem pontuação", c.buscarPorCpf("987.654.321-00") == ana && c.buscarPorCpf("98765432100") == ana);
        verificar("busca por CPF inexistente retorna null", c.buscarPorCpf("529.982.247-25") == null);
        verificar("CPF duplicado é recusado", lancaExcecao(() -> c.cadastrarPaciente("Outra Pessoa", "987.654.321-00", 20, "7133334444")));
        verificar("CPF com dígitos verificadores errados é recusado", lancaExcecao(() -> c.cadastrarPaciente("Fulano Teste", "123.456.789-00", 20, "7133334444")));
        verificar("CPF com todos os dígitos iguais é recusado", lancaExcecao(() -> c.cadastrarPaciente("Fulano Teste", "111.111.111-11", 20, "7133334444")));
        verificar("CPF incompleto é recusado", lancaExcecao(() -> c.cadastrarPaciente("Fulano Teste", "123.456", 20, "7133334444")));
        verificar("nome vazio é recusado", lancaExcecao(() -> c.cadastrarPaciente("  ", "529.982.247-25", 20, "7133334444")));
        verificar("nome com números é recusado", lancaExcecao(() -> c.cadastrarPaciente("Fulano 123", "529.982.247-25", 20, "7133334444")));
        verificar("idade negativa é recusada", lancaExcecao(() -> c.cadastrarPaciente("Fulano Teste", "529.982.247-25", -1, "7133334444")));
        verificar("idade acima do limite é recusada", lancaExcecao(() -> c.cadastrarPaciente("Fulano Teste", "529.982.247-25", 121, "7133334444")));
        verificar("telefone sem DDD é recusado", lancaExcecao(() -> c.cadastrarPaciente("Fulano Teste", "529.982.247-25", 20, "33334444")));
        verificar("nenhum cadastro inválido entrou na lista", c.totalPacientes() == 1);

        Paciente joao = c.cadastrarPaciente("João Carlos Oliveira", "234.567.890-92", 62, "(71) 98234-5678");
        Paciente maria = c.cadastrarPaciente("Maria Aparecida Silva", "123.456.789-09", 45, "(71) 99123-4567");
        Paciente pedro = c.cadastrarPaciente("Pedro Henrique Lima", "529.982.247-25", 8, "(71) 3333-4444");
        LocalDateTime t = LocalDateTime.now();
        Senha sAna = c.gerarSenha(ana, Prioridade.NORMAL, t.minusMinutes(30));
        Senha sJoao = c.gerarSenha(joao, Prioridade.PRIORITARIO, t.minusMinutes(20));
        Senha sMaria = c.gerarSenha(maria, Prioridade.URGENTE, t.minusMinutes(10));
        Senha sPedro = c.gerarSenha(pedro, Prioridade.PRIORITARIO, t.minusMinutes(5));
        List<Senha> fila = c.listarFila();
        verificar("fila ordena por prioridade (Urgente, Prioritário, Prioritário, Normal)",
                fila.get(0) == sMaria && fila.get(1) == sJoao && fila.get(2) == sPedro && fila.get(3) == sAna);
        verificar("mesma prioridade respeita ordem de chegada (FIFO)", fila.indexOf(sJoao) < fila.indexOf(sPedro));
        verificar("números de senha são sequenciais", sAna.getNumero() == 1 && sPedro.getNumero() == 4);
        verificar("código da senha formatado", sMaria.getCodigo().equals("A003"));
        verificar("contagem por prioridade", c.contarNaFila(Prioridade.PRIORITARIO) == 2 && c.contarNaFila(Prioridade.URGENTE) == 1);
        verificar("paciente com senha ativa não gera outra", lancaExcecao(() -> c.gerarSenha(ana, Prioridade.URGENTE)));
        verificar("gerar senha sem prioridade é recusado", lancaExcecao(() -> c.gerarSenha(ana, null)));
        verificar("gerar senha sem paciente é recusado", lancaExcecao(() -> c.gerarSenha(null, Prioridade.NORMAL)));

        verificar("finalizar sem atendimento é recusado", lancaExcecao(() -> c.finalizarAtendimentoAtual()));
        Senha chamada = c.chamarProximoPaciente();
        verificar("chama primeiro a de maior prioridade", chamada == sMaria && chamada.getStatus().equals(Senha.EM_ATENDIMENTO));
        verificar("fila diminui após a chamada", c.totalNaFila() == 3 && c.totalEmAtendimento() == 1);
        verificar("não chama outro paciente com atendimento em andamento", lancaExcecao(() -> c.chamarProximoPaciente()));
        verificar("paciente em atendimento não gera nova senha", lancaExcecao(() -> c.gerarSenha(maria, Prioridade.URGENTE)));
        Senha finalizada = c.finalizarAtendimentoAtual();
        verificar("finalização muda status e registra no histórico", finalizada == sMaria && finalizada.getStatus().equals(Senha.FINALIZADO) && c.totalAtendidos() == 1);
        verificar("atendimento atual fica vazio", c.getAtendimentoAtual() == null && c.totalEmAtendimento() == 0);
        c.chamarProximoPaciente();
        c.finalizarAtendimentoAtual();
        List<Senha> historico = c.listarHistorico();
        verificar("histórico é LIFO (mais recente primeiro)", historico.size() == 2 && historico.get(0) == sJoao && historico.get(1) == sMaria);
        verificar("paciente finalizado pode gerar nova senha", c.gerarSenha(maria, Prioridade.NORMAL).getNumero() == 5);

        Clinica vazia = new Clinica();
        verificar("chamar com fila vazia é recusado", lancaExcecao(() -> vazia.chamarProximoPaciente()));
        verificar("filtro por nome", c.filtrarPacientes("joão").size() == 1 && c.filtrarPacientes("").size() == 4);
        verificar("filtro por CPF parcial", c.filtrarPacientes("987.654").size() == 1);
        verificar("últimos cadastrados em ordem inversa", c.ultimosCadastrados(2).get(0) == pedro);

        Clinica exemplo = new Clinica();
        DadosExemplo.carregar(exemplo);
        verificar("dados de exemplo: 4 pacientes e 3 na fila", exemplo.totalPacientes() == 4 && exemplo.totalNaFila() == 3);
        verificar("dados de exemplo só carregam em sistema vazio", lancaExcecao(() -> DadosExemplo.carregar(exemplo)));

        System.out.println();
        System.out.println(total + " verificações, " + falhas + " falha(s).");
        System.exit(falhas == 0 ? 0 : 1);
    }
}
