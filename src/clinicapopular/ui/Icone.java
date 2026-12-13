package clinicapopular.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

public class Icone extends JComponent {
    public enum Tipo {
        PESSOAS, CORACAO, PRANCHETA, GRADE, PULSO
    }

    private final Tipo tipo;
    private final Color cor;
    private Color fundo;
    private boolean circular;

    public Icone(Tipo tipo, Color cor, int tamanho) {
        this.tipo = tipo;
        this.cor = cor;
        setOpaque(false);
        setPreferredSize(new Dimension(tamanho, tamanho));
    }

    public Icone comFundo(Color fundo, boolean circular) {
        this.fundo = fundo;
        this.circular = circular;
        return this;
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth();
        int h = getHeight();
        if (fundo != null) {
            g2.setColor(fundo);
            if (circular) {
                g2.fillOval(0, 0, w, h);
            } else {
                g2.fillRoundRect(0, 0, w, h, w / 3, h / 3);
            }
        }
        double lado = Math.min(w, h) * (fundo != null ? 0.55 : 1.0);
        g2.translate((w - lado) / 2.0, (h - lado) / 2.0);
        g2.scale(lado / 24.0, lado / 24.0);
        g2.setColor(cor);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (tipo) {
            case PULSO:
                Path2D pulso = new Path2D.Double();
                pulso.moveTo(2, 12);
                pulso.lineTo(7, 12);
                pulso.lineTo(9.5, 5);
                pulso.lineTo(14, 19);
                pulso.lineTo(16.5, 12);
                pulso.lineTo(22, 12);
                g2.draw(pulso);
                break;
            case PESSOAS:
                g2.draw(new Ellipse2D.Double(8, 4, 7, 7));
                g2.draw(new Arc2D.Double(4.5, 14, 14, 14, 0, 180, Arc2D.OPEN));
                break;
            case CORACAO:
                Path2D coracao = new Path2D.Double();
                coracao.moveTo(12, 21);
                coracao.curveTo(5, 15, 2, 11, 2, 7.5);
                coracao.curveTo(2, 4.5, 4.5, 3, 7, 3);
                coracao.curveTo(9, 3, 11, 4, 12, 6);
                coracao.curveTo(13, 4, 15, 3, 17, 3);
                coracao.curveTo(19.5, 3, 22, 4.5, 22, 7.5);
                coracao.curveTo(22, 11, 19, 15, 12, 21);
                coracao.closePath();
                g2.draw(coracao);
                break;
            case PRANCHETA:
                g2.draw(new RoundRectangle2D.Double(5, 3, 14, 18, 3, 3));
                g2.draw(new Line2D.Double(8.5, 9, 15.5, 9));
                g2.draw(new Line2D.Double(8.5, 13, 15.5, 13));
                g2.draw(new Line2D.Double(8.5, 17, 12.5, 17));
                break;
            default:
                g2.draw(new RoundRectangle2D.Double(3, 3, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Double(14, 3, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Double(3, 14, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Double(14, 14, 7, 7, 2, 2));
                break;
        }
        g2.dispose();
    }
}
