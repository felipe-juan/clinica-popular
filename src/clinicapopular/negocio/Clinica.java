package clinicapopular.negocio;

import clinicapopular.dados.FilaPrioridade;
import clinicapopular.dados.HistoricoAtendimentos;
import clinicapopular.dados.Paciente;
import clinicapopular.dados.Prioridade;
import clinicapopular.dados.Senha;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Clinica {
    public static final boolean VALIDAR_DIGITOS_CPF = true;
    public static final int IDADE_MAXIMA = 120;

    private ArrayList<Paciente> pacientes;
    private FilaPrioridade filaAtendimento;
    private HistoricoAtendimentos historico;
    private int proximoIdPaciente;
    private int proximaSenha;
    private Senha atendimentoAtual;

    public Clinica() {
        pacientes = new ArrayList<Paciente>();
        filaAtendimento = new FilaPrioridade();
        historico = new HistoricoAtendimentos();
        proximoIdPaciente = 1;
        proximaSenha = 1;
        atendimentoAtual = null;
    }

    public Paciente cadastrarPaciente(String nome, String cpf, int idade, String telefone) {
        String nomeLimpo = nome == null ? "" : nome.trim().replaceAll("\\s+", " ");
        if (nomeLimpo.length() < 3 || !nomeLimpo.matches("[\\p{L}' .-]+")) {
            throw new RegraNegocioException("Informe o nome completo do paciente (somente letras).");
        }
        String cpfDigitos = Validador.somenteDigitos(cpf);
        if (cpfDigitos.length() != 11) {
            throw new RegraNegocioException("O CPF deve ter 11 dígitos.");
        }
        if (VALIDAR_DIGITOS_CPF && !Validador.cpfValido(cpfDigitos)) {
            throw new RegraNegocioException("CPF inválido. Confira os números digitados.");
        }
        if (buscarPorCpf(cpfDigitos) != null) {
            throw new RegraNegocioException("Já existe um paciente cadastrado com este CPF.");
        }
        if (idade < 0 || idade > IDADE_MAXIMA) {
            throw new RegraNegocioException("A idade deve estar entre 0 e " + IDADE_MAXIMA + " anos.");
        }
        String telefoneDigitos = Validador.somenteDigitos(telefone);
        if (telefoneDigitos.length() != 10 && telefoneDigitos.length() != 11) {
            throw new RegraNegocioException("Informe o telefone com DDD (10 ou 11 dígitos).");
        }
        Paciente paciente = new Paciente(proximoIdPaciente, nomeLimpo, Validador.formatarCpf(cpfDigitos), idade,
                Validador.formatarTelefone(telefoneDigitos));
        proximoIdPaciente++;
        pacientes.add(paciente);
        return paciente;
    }

    public Paciente buscarPorCpf(String cpf) {
        String digitos = Validador.somenteDigitos(cpf);
        if (digitos.isEmpty()) {
            return null;
        }
        for (int i = 0; i < pacientes.size(); i++) {
            if (Validador.somenteDigitos(pacientes.get(i).getCpf()).equals(digitos)) {
                return pacientes.get(i);
            }
        }
        return null;
    }

    public List<Paciente> filtrarPacientes(String termo) {
        String texto = termo == null ? "" : termo.trim().toLowerCase();
        String digitos = Validador.somenteDigitos(termo);
        List<Paciente> encontrados = new ArrayList<Paciente>();
        for (int i = 0; i < pacientes.size(); i++) {
            Paciente p = pacientes.get(i);
            boolean porNome = p.getNome().toLowerCase().contains(texto);
            boolean porCpf = !digitos.isEmpty() && Validador.somenteDigitos(p.getCpf()).contains(digitos);
            if (texto.isEmpty() || porNome || porCpf) {
                encontrados.add(p);
            }
        }
        return encontrados;
    }

    public List<Paciente> ultimosCadastrados(int quantidade) {
        List<Paciente> ultimos = new ArrayList<Paciente>();
        for (int i = pacientes.size() - 1; i >= 0 && ultimos.size() < quantidade; i--) {
            ultimos.add(pacientes.get(i));
        }
        return ultimos;
    }

    public boolean pacienteTemSenhaAtiva(Paciente paciente) {
        if (filaAtendimento.contemPaciente(paciente)) {
            return true;
        }
        return atendimentoAtual != null && atendimentoAtual.getPaciente() == paciente;
    }

    public Senha gerarSenha(Paciente paciente, Prioridade prioridade) {
        return gerarSenha(paciente, prioridade, LocalDateTime.now());
    }

    public Senha gerarSenha(Paciente paciente, Prioridade prioridade, LocalDateTime chegada) {
        if (paciente == null) {
            throw new RegraNegocioException("Paciente não encontrado. Cadastre na recepção primeiro.");
        }
        if (prioridade == null) {
            throw new RegraNegocioException("Selecione a classificação de prioridade.");
        }
        if (pacienteTemSenhaAtiva(paciente)) {
            throw new RegraNegocioException("Este paciente já possui uma senha aguardando ou em atendimento.");
        }
        Senha senha = new Senha(proximaSenha, paciente, prioridade, chegada);
        proximaSenha++;
        filaAtendimento.adicionar(senha);
        return senha;
    }

    public Senha chamarProximoPaciente() {
        if (atendimentoAtual != null) {
            throw new RegraNegocioException("Finalize o atendimento em andamento (" + atendimentoAtual.getCodigo()
                    + ") antes de chamar o próximo paciente.");
        }
        Senha proxima = filaAtendimento.chamarProximo();
        if (proxima == null) {
            throw new RegraNegocioException("Não há pacientes aguardando na fila.");
        }
        proxima.setStatus(Senha.EM_ATENDIMENTO);
        atendimentoAtual = proxima;
        return proxima;
    }

    public Senha finalizarAtendimentoAtual() {
        if (atendimentoAtual == null) {
            throw new RegraNegocioException("Não há atendimento em andamento.");
        }
        Senha finalizada = atendimentoAtual;
        historico.registrar(finalizada);
        atendimentoAtual = null;
        return finalizada;
    }

    public Senha getAtendimentoAtual() {
        return atendimentoAtual;
    }

    public List<Paciente> getPacientes() {
        return Collections.unmodifiableList(pacientes);
    }

    public List<Senha> listarFila() {
        return filaAtendimento.listarTodas();
    }

    public List<Senha> listarHistorico() {
        return historico.listarMaisRecentesPrimeiro();
    }

    public int totalPacientes() {
        return pacientes.size();
    }

    public int totalNaFila() {
        return filaAtendimento.tamanho();
    }

    public int totalEmAtendimento() {
        return atendimentoAtual == null ? 0 : 1;
    }

    public int totalAtendidos() {
        return historico.tamanho();
    }

    public int contarNaFila(Prioridade prioridade) {
        return filaAtendimento.contarPorPrioridade(prioridade);
    }
}
