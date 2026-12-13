package clinicapopular.ui;

import clinicapopular.negocio.Clinica;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public abstract class TelaBase extends JPanel {
    protected final Navegador nav;
    protected final Clinica clinica;
    protected final Pilha corpo = new Pilha();
    private final JPanel abaixoCabecalho = new JPanel(new BorderLayout());
    private final JPanel faixaAviso = new JPanel(new BorderLayout());
    private final PainelArredondado caixaAviso = new PainelArredondado(Tema.ERRO_FUNDO, null, 12);
    private final JLabel textoAviso = new JLabel();

    protected TelaBase(Navegador nav, JComponent cabecalho) {
        super(new BorderLayout());
        this.nav = nav;
        this.clinica = nav.getClinica();
        setBackground(Tema.FUNDO);

        textoAviso.setFont(Tema.fonte(Font.BOLD, 12f));
        caixaAviso.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        caixaAviso.add(textoAviso, BorderLayout.CENTER);
        faixaAviso.setOpaque(false);
        faixaAviso.setBorder(BorderFactory.createEmptyBorder(10, 14, 0, 14));
        faixaAviso.add(caixaAviso, BorderLayout.CENTER);
        faixaAviso.setVisible(false);
        abaixoCabecalho.setOpaque(false);
        abaixoCabecalho.add(faixaAviso, BorderLayout.CENTER);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(cabecalho, BorderLayout.NORTH);
        topo.add(abaixoCabecalho, BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);

        corpo.setBorder(BorderFactory.createEmptyBorder(14, 14, 18, 14));
        JScrollPane rolagem = new JScrollPane(corpo);
        rolagem.setBorder(null);
        rolagem.getViewport().setBackground(Tema.FUNDO);
        rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        add(rolagem, BorderLayout.CENTER);
    }

    protected void definirBarra(JComponent barra) {
        abaixoCabecalho.add(barra, BorderLayout.NORTH);
    }

    protected void mostrarAviso(String mensagem, boolean erro) {
        Color texto = erro ? Tema.ERRO : Tema.SUCESSO;
        caixaAviso.setBackground(erro ? Tema.ERRO_FUNDO : Tema.SUCESSO_FUNDO);
        textoAviso.setForeground(texto);
        textoAviso.setText("<html><body style='width:300px'>" + mensagem + "</body></html>");
        faixaAviso.setVisible(true);
        revalidate();
        repaint();
    }

    protected void ocultarAviso() {
        faixaAviso.setVisible(false);
    }

    public final void exibir(Object dados) {
        ocultarAviso();
        aoExibir(dados);
        corpo.revalidate();
        corpo.repaint();
        revalidate();
        repaint();
    }

    protected abstract void aoExibir(Object dados);
}
