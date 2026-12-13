package clinicapopular.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

public class BotaoArredondado extends JButton {
    private Color fundo;
    private Color corBorda;
    private final int raio;

    public BotaoArredondado(String texto, Color fundo, Color corTexto, Color corBorda) {
        super(texto);
        this.fundo = fundo;
        this.corBorda = corBorda;
        this.raio = 12;
        setForeground(corTexto);
        setFont(Tema.fonte(java.awt.Font.BOLD, 13f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(100, 44));
    }

    public static BotaoArredondado primario(String texto) {
        return new BotaoArredondado(texto, Tema.AZUL, Color.WHITE, null);
    }

    public static BotaoArredondado secundario(String texto) {
        return new BotaoArredondado(texto, Color.WHITE, Tema.TEXTO, Tema.BORDA);
    }

    public static BotaoArredondado escuro(String texto) {
        return new BotaoArredondado(texto, Tema.ESCURO, Color.WHITE, null);
    }

    public void setCores(Color fundo, Color corTexto, Color corBorda) {
        this.fundo = fundo;
        this.corBorda = corBorda;
        setForeground(corTexto);
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color cor = fundo;
        if (!isEnabled()) {
            cor = new Color(0xD6DBE6);
        } else if (getModel().isPressed()) {
            cor = escurecer(fundo, 0.80f);
        } else if (getModel().isRollover()) {
            cor = escurecer(fundo, 0.92f);
        }
        g2.setColor(cor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
        if (corBorda != null && isEnabled()) {
            g2.setColor(corBorda);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
        }
        g2.dispose();
        if (!isEnabled()) {
            Color antigo = getForeground();
            setForeground(new Color(0x8A93A6));
            super.paintComponent(g);
            setForeground(antigo);
        } else {
            super.paintComponent(g);
        }
    }

    private static Color escurecer(Color c, float fator) {
        return new Color(Math.round(c.getRed() * fator), Math.round(c.getGreen() * fator),
                Math.round(c.getBlue() * fator));
    }
}
