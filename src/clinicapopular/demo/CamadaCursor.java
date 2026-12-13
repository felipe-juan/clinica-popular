package clinicapopular.demo;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Painel transparente que fica por cima da janela inteira (glass pane). Desenha um cursor de mouse
 * simulado e uma onda a cada clique, para que o cursor apareça em qualquer gravador de tela.
 * Também bloqueia o mouse real durante a demonstração.
 */
public class CamadaCursor extends JComponent {
    private double x = -100;
    private double y = -100;
    private boolean pressionado;
    private final List<double[]> ondas = new ArrayList<double[]>();

    public CamadaCursor() {
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
        });
        addMouseMotionListener(new MouseAdapter() {
        });
        BufferedImage vazio = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        setCursor(Toolkit.getDefaultToolkit().createCustomCursor(vazio, new Point(0, 0), "oculto"));
        new Timer(16, e -> {
            synchronized (ondas) {
                long agora = System.nanoTime();
                for (int i = ondas.size() - 1; i >= 0; i--) {
                    if (agora - (long) ondas.get(i)[2] > 600_000_000L) {
                        ondas.remove(i);
                    }
                }
            }
            repaint();
        }).start();
    }

    public void posicionar(double nx, double ny) {
        x = nx;
        y = ny;
    }

    public double getXc() {
        return x;
    }

    public double getYc() {
        return y;
    }

    public void pressionar(boolean p) {
        pressionado = p;
    }

    public void onda() {
        synchronized (ondas) {
            ondas.add(new double[] { x, y, System.nanoTime() });
        }
    }

    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        long agora = System.nanoTime();
        synchronized (ondas) {
            for (double[] o : ondas) {
                double t = (agora - (long) o[2]) / 600_000_000.0;
                if (t < 0 || t > 1) {
                    continue;
                }
                float alfa = (float) (0.55 * (1 - t));
                double raio = 8 + 34 * t;
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alfa));
                g.setColor(new Color(0x2563EB));
                g.setStroke(new BasicStroke(4f));
                g.drawOval((int) (o[0] - raio), (int) (o[1] - raio), (int) (raio * 2), (int) (raio * 2));
                g.setColor(new Color(0x93C5FD));
                g.fillOval((int) (o[0] - raio / 2), (int) (o[1] - raio / 2), (int) raio, (int) raio);
            }
        }
        g.setComposite(AlphaComposite.SrcOver);
        if (x > -50) {
            double escala = (pressionado ? 0.86 : 1.0) * 1.35;
            g.translate(x, y);
            g.scale(escala, escala);
            Path2D seta = new Path2D.Double();
            seta.moveTo(0, 0);
            seta.lineTo(0, 17);
            seta.lineTo(4.4, 13.2);
            seta.lineTo(7.6, 20.5);
            seta.lineTo(10.6, 19.2);
            seta.lineTo(7.5, 12.2);
            seta.lineTo(13, 12);
            seta.closePath();
            g.translate(1.6, 2.2);
            g.setColor(new Color(0, 0, 0, 80));
            g.fill(seta);
            g.translate(-1.6, -2.2);
            g.setColor(Color.WHITE);
            g.fill(seta);
            g.setColor(new Color(0x111827));
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(seta);
        }
        g.dispose();
    }
}
