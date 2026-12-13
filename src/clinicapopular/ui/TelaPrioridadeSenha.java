package clinicapopular.ui;

import clinicapopular.dados.Paciente;
import clinicapopular.dados.Prioridade;
import clinicapopular.dados.Senha;
import clinicapopular.negocio.RegraNegocioException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class TelaPrioridadeSenha extends TelaBase {
    private Paciente paciente;
    private Prioridade escolhida;
    private Senha emitida;
    private String horaVisita;

    public TelaPrioridadeSenha(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Enfermagem · Prioridade e senha", Telas.ENF_01));
    }

    protected void aoExibir(Object dados) {
        paciente = (Paciente) dados;
        escolhida = null;
        emitida = null;
        horaVisita = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        montar();
    }

    private void montar() {
        corpo.limpar();
        Cartao dados = new Cartao(14);
        dados.adicionar(Componentes.secao("Dados do paciente"));
        JPanel identificacao = new JPanel(new BorderLayout(10, 0));
        identificacao.setOpaque(false);
        identificacao.add(Componentes.avatar(paciente, 40), BorderLayout.WEST);
        Pilha nomes = new Pilha();
        nomes.adicionar(Componentes.texto(paciente.getNome(), 14f, Font.BOLD, Tema.TEXTO));
        nomes.adicionar(Componentes.texto(Formato.anos(paciente) + " · " + paciente.getCpf(), 11.5f, Font.PLAIN,
                Tema.TEXTO_SUAVE), 2);
        identificacao.add(nomes, BorderLayout.CENTER);
        dados.adicionar(identificacao, 10);
        String hora = emitida == null ? horaVisita : emitida.getHoraChegada();
        dados.adicionar(Componentes.caixaInfo("Horário de chegada", hora), 10);
        corpo.adicionar(dados);

        if (emitida == null) {
            Cartao classificacao = new Cartao(14);
            classificacao.adicionar(Componentes.secao("Classificação de prioridade"));
            classificacao.adicionar(Componentes.colunas(3, 8, botaoPrioridade(Prioridade.URGENTE),
                    botaoPrioridade(Prioridade.PRIORITARIO), botaoPrioridade(Prioridade.NORMAL)), 10);
            BotaoArredondado emitir = BotaoArredondado.primario("Emitir senha");
            emitir.addActionListener(e -> emitir());
            classificacao.adicionar(emitir, 14);
            corpo.adicionar(classificacao, 12);
        } else {
            Prioridade p = emitida.getPrioridade();
            Cartao senha = new Cartao(16);
            JLabel titulo = Componentes.texto("SENHA GERADA", 11f, Font.BOLD, Tema.TEXTO_SUAVE);
            titulo.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel codigo = Componentes.texto(emitida.getCodigo(), 38f, Font.BOLD, Tema.corTexto(p));
            codigo.setHorizontalAlignment(SwingConstants.CENTER);
            JLabel prioridade = Componentes.texto(p.getRotulo(), 12f, Font.BOLD, Tema.corTexto(p));
            prioridade.setHorizontalAlignment(SwingConstants.CENTER);
            senha.adicionar(titulo);
            senha.adicionar(codigo, 4);
            senha.adicionar(prioridade, 2);
            BotaoArredondado verFila = BotaoArredondado.primario("Ver fila de espera");
            verFila.addActionListener(e -> nav.ir(Telas.ENF_03));
            BotaoArredondado proximo = BotaoArredondado.secundario("Próximo paciente");
            proximo.addActionListener(e -> nav.ir(Telas.ENF_01));
            senha.adicionar(verFila, 16);
            senha.adicionar(proximo, 8);
            corpo.adicionar(senha, 12);
        }
        corpo.revalidate();
        corpo.repaint();
    }

    private BotaoArredondado botaoPrioridade(Prioridade prioridade) {
        Color cor = Tema.corTexto(prioridade);
        boolean marcado = prioridade == escolhida;
        BotaoArredondado botao = new BotaoArredondado(prioridade.getRotulo(), marcado ? cor : Tema.corFundo(prioridade),
                marcado ? Color.WHITE : cor, cor);
        botao.setPreferredSize(new java.awt.Dimension(90, 42));
        botao.addActionListener(e -> {
            escolhida = prioridade;
            ocultarAviso();
            montar();
        });
        return botao;
    }

    private void emitir() {
        try {
            emitida = clinica.gerarSenha(paciente, escolhida);
            montar();
        } catch (RegraNegocioException ex) {
            mostrarAviso(ex.getMessage(), true);
        }
    }
}
