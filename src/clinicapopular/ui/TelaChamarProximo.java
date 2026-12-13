package clinicapopular.ui;

import clinicapopular.dados.Senha;
import clinicapopular.negocio.RegraNegocioException;
import java.awt.Font;
import java.util.List;

public class TelaChamarProximo extends TelaBase {
    public TelaChamarProximo(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Médico", Telas.PERFIL));
    }

    protected void aoExibir(Object dados) {
        if (dados instanceof String) {
            mostrarAviso((String) dados, false);
        }
        corpo.limpar();
        corpo.adicionar(Componentes.colunas(2, 10,
                Componentes.estatistica(String.valueOf(clinica.totalNaFila()), "Na fila", Tema.AZUL, Tema.BRANCO),
                Componentes.estatistica(String.valueOf(clinica.totalEmAtendimento()), "Em atendimento", Tema.TEXTO,
                        Tema.BRANCO)));
        Senha atual = clinica.getAtendimentoAtual();
        if (atual != null) {
            BotaoArredondado retomar = BotaoArredondado.escuro("Ver atendimento em andamento (" + atual.getCodigo() + ")");
            retomar.addActionListener(e -> nav.ir(Telas.MED_02));
            corpo.adicionar(retomar, 12);
        } else {
            BotaoArredondado chamar = BotaoArredondado.primario("Chamar próximo paciente");
            chamar.setEnabled(clinica.totalNaFila() > 0);
            chamar.addActionListener(e -> chamar());
            corpo.adicionar(chamar, 12);
        }
        corpo.adicionar(Componentes.secao("Próximos na fila"), 16);
        List<Senha> fila = clinica.listarFila();
        if (fila.isEmpty()) {
            corpo.adicionar(Componentes.texto("Nenhum paciente aguardando.", 12f, Font.PLAIN, Tema.TEXTO_SUAVE), 8);
        }
        for (Senha s : fila) {
            corpo.adicionar(Componentes.linhaSenha(s, s.getCodigo(),
                    Formato.anos(s.getPaciente()) + " · " + Formato.tempoChegada(s), null), 8);
        }
    }

    private void chamar() {
        try {
            clinica.chamarProximoPaciente();
            nav.ir(Telas.MED_02);
        } catch (RegraNegocioException ex) {
            mostrarAviso(ex.getMessage(), true);
        }
    }
}
