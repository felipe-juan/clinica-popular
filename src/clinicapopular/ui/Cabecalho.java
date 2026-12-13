package clinicapopular.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

public final class Cabecalho {
    private Cabecalho() {
    }

    public static JComponent padrao(Navegador nav, String subtitulo, String telaVoltar) {
        JPanel faixa = new JPanel(new BorderLayout(10, 0));
        faixa.setBackground(Tema.AZUL);
        faixa.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerda.setOpaque(false);
        esquerda.add(new BotaoVoltar(nav, telaVoltar));
        esquerda.add(new Icone(Icone.Tipo.PULSO, Color.WHITE, 36).comFundo(new Color(255, 255, 255, 50), true));

        JPanel textos = new JPanel(new BorderLayout());
        textos.setOpaque(false);
        textos.add(Componentes.texto("Clínica Popular", 14f, Font.BOLD, Color.WHITE), BorderLayout.CENTER);
        textos.add(Componentes.texto(subtitulo, 11f, Font.PLAIN, new Color(0xCFE0FF)), BorderLayout.SOUTH);

        faixa.add(esquerda, BorderLayout.WEST);
        faixa.add(textos, BorderLayout.CENTER);
        return faixa;
    }

    public static JComponent inicial() {
        JPanel faixa = new JPanel(new BorderLayout(0, 18));
        faixa.setBackground(Tema.AZUL);
        faixa.setBorder(BorderFactory.createEmptyBorder(34, 24, 30, 24));
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logo.setOpaque(false);
        logo.add(new Icone(Icone.Tipo.PULSO, Tema.AZUL, 52).comFundo(Color.WHITE, false));
        JPanel textos = new JPanel(new BorderLayout(0, 4));
        textos.setOpaque(false);
        textos.add(Componentes.texto("Clínica Popular", 22f, Font.BOLD, Color.WHITE), BorderLayout.CENTER);
        textos.add(Componentes.texto("Selecione seu perfil de acesso", 12f, Font.PLAIN, new Color(0xCFE0FF)),
                BorderLayout.SOUTH);
        faixa.add(logo, BorderLayout.NORTH);
        faixa.add(textos, BorderLayout.CENTER);
        return faixa;
    }

    private static class BotaoVoltar extends JButton {
        BotaoVoltar(Navegador nav, String telaVoltar) {
            setPreferredSize(new Dimension(34, 34));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setToolTipText("Voltar");
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> nav.ir(telaVoltar));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, getModel().isRollover() ? 90 : 50));
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(Color.WHITE);
            g2.setStroke(new java.awt.BasicStroke(2.2f, java.awt.BasicStroke.CAP_ROUND,
                    java.awt.BasicStroke.JOIN_ROUND));
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g2.drawLine(cx + 5, cy, cx - 5, cy);
            g2.drawLine(cx - 5, cy, cx, cy - 5);
            g2.drawLine(cx - 5, cy, cx, cy + 5);
            g2.dispose();
        }
    }
}
