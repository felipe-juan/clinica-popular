package clinicapopular.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

public class Chip extends JLabel {
    private final Color fundo;

    public Chip(String texto, Color fundo, Color corTexto) {
        this(texto, fundo, corTexto, 11f, 3, 9);
    }

    public Chip(String texto, Color fundo, Color corTexto, float tamanhoFonte, int vertical, int horizontal) {
        super(texto, JLabel.CENTER);
        this.fundo = fundo;
        setForeground(corTexto);
        setFont(Tema.fonte(Font.BOLD, tamanhoFonte));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal));
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fundo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
