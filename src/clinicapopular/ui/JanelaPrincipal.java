package clinicapopular.ui;

import clinicapopular.negocio.Clinica;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class JanelaPrincipal extends JFrame implements Navegador {
    private final Clinica clinica;
    private final CardLayout cartas = new CardLayout();
    private final JPanel area = new JPanel(cartas);
    private final Map<String, TelaBase> telas = new HashMap<String, TelaBase>();

    public JanelaPrincipal(Clinica clinica) {
        super("Clínica Popular — Fila de Atendimento");
        this.clinica = clinica;
        registrar(Telas.PERFIL, new TelaPerfil(this));
        registrar(Telas.REC_01, new TelaMenuRecepcao(this));
        registrar(Telas.REC_02, new TelaCadastroPaciente(this));
        registrar(Telas.REC_03, new TelaBuscaCpf(this));
        registrar(Telas.ENF_01, new TelaPainelTriagem(this));
        registrar(Telas.ENF_02, new TelaPrioridadeSenha(this));
        registrar(Telas.ENF_03, new TelaFilaEspera(this));
        registrar(Telas.MED_01, new TelaChamarProximo(this));
        registrar(Telas.MED_02, new TelaEmAtendimento(this));
        registrar(Telas.ADM_01, new TelaDashboard(this));
        registrar(Telas.ADM_02, new TelaListaPacientes(this));
        registrar(Telas.ADM_03, new TelaFilaPrioridade(this));
        registrar(Telas.ADM_04, new TelaHistoricoPilha(this));

        setContentPane(area);
        setIconImage(criarIcone());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(400, 620));
        setSize(440, 820);
        setLocationRelativeTo(null);
        ir(Telas.PERFIL, null);
    }

    private void registrar(String codigo, TelaBase tela) {
        telas.put(codigo, tela);
        area.add(tela, codigo);
    }

    public void ir(String tela, Object dados) {
        TelaBase destino = telas.get(tela);
        destino.exibir(dados);
        cartas.show(area, tela);
    }

    public Clinica getClinica() {
        return clinica;
    }

    private static BufferedImage criarIcone() {
        BufferedImage imagem = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = imagem.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Tema.AZUL);
        g.fillRoundRect(0, 0, 63, 63, 18, 18);
        g.setColor(java.awt.Color.WHITE);
        g.setStroke(new java.awt.BasicStroke(5f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        g.drawPolyline(new int[] { 8, 22, 29, 40, 46, 56 }, new int[] { 32, 32, 14, 50, 32, 32 }, 6);
        g.dispose();
        return imagem;
    }
}
