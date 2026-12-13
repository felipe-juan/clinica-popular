package clinicapopular.ui;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

public class Avatar extends JComponent {
    private final String letra;
    private final int tamanho;

    public Avatar(String letra, int tamanho) {
        this.letra = letra;
        this.tamanho = tamanho;
        setOpaque(false);
        setPreferredSize(new Dimension(tamanho, tamanho));
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Tema.AZUL_CLARO);
        g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
        g2.setColor(Tema.AZUL);
        g2.setFont(Tema.fonte(Font.BOLD, tamanho * 0.42f));
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(letra)) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(letra, x, y);
        g2.dispose();
    }
}
