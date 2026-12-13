package clinicapopular.ui;

import clinicapopular.dados.Paciente;
import clinicapopular.negocio.RegraNegocioException;

public class TelaCadastroPaciente extends TelaBase {
    private final CampoTexto campoNome = new CampoTexto("Nome e sobrenome", CampoTexto.Mascara.NENHUMA);
    private final CampoTexto campoCpf = new CampoTexto("000.000.000-00", CampoTexto.Mascara.CPF);
    private final CampoTexto campoIdade = new CampoTexto("Anos", CampoTexto.Mascara.NUMERO);
    private final CampoTexto campoTelefone = new CampoTexto("(00) 00000-0000", CampoTexto.Mascara.TELEFONE);

    public TelaCadastroPaciente(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Recepção · Cadastro de paciente", Telas.REC_01));
        BotaoArredondado salvar = BotaoArredondado.primario("Salvar paciente");
        salvar.addActionListener(e -> salvar());
        campoTelefone.addActionListener(e -> salvar());
        Cartao formulario = new Cartao(14);
        formulario.adicionar(Componentes.campoComRotulo("Nome completo", campoNome));
        formulario.adicionar(Componentes.campoComRotulo("CPF", campoCpf), 12);
        formulario.adicionar(Componentes.colunas(2, 10, Componentes.campoComRotulo("Idade", campoIdade),
                Componentes.campoComRotulo("Telefone", campoTelefone)), 12);
        formulario.adicionar(salvar, 16);
        corpo.adicionar(formulario);
    }

    private void salvar() {
        int idade;
        try {
            idade = Integer.parseInt(campoIdade.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarAviso("Informe a idade do paciente (somente números).", true);
            return;
        }
        try {
            Paciente paciente = clinica.cadastrarPaciente(campoNome.getText(), campoCpf.getText(), idade,
                    campoTelefone.getText());
            nav.ir(Telas.REC_01, "Paciente cadastrado com sucesso: <b>" + paciente.getNome() + "</b> (Id "
                    + paciente.getId() + ").");
        } catch (RegraNegocioException ex) {
            mostrarAviso(ex.getMessage(), true);
        }
    }

    protected void aoExibir(Object dados) {
        campoNome.setText("");
        campoCpf.setText("");
        campoIdade.setText("");
        campoTelefone.setText("");
        campoNome.requestFocusInWindow();
    }
}
