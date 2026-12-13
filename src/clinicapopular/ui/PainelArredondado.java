package clinicapopular.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class PainelArredondado extends JPanel {
    private Color corBorda;
    private int raio;

    public PainelArredondado(Color fundo, Color corBorda, int raio) {
        this(new BorderLayout(), fundo, corBorda, raio);
    }

    public PainelArredondado(LayoutManager layout, Color fundo, Color corBorda, int raio) {
        super(layout);
        this.corBorda = corBorda;
        this.raio = raio;
        setOpaque(false);
        setBackground(fundo);
    }

    public void setCorBorda(Color corBorda) {
        this.corBorda = corBorda;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
        if (corBorda != null) {
            g2.setColor(corBorda);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
