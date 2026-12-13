package clinicapopular.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public class BarraAbas extends JPanel {
    public BarraAbas(Navegador nav, String ativa) {
        super(new GridLayout(1, 4));
        setBackground(Tema.BRANCO);
        setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA));
        String[][] abas = { { "Geral", Telas.ADM_01 }, { "Pacientes", Telas.ADM_02 }, { "Fila", Telas.ADM_03 },
                { "Histórico", Telas.ADM_04 } };
        for (String[] aba : abas) {
            final String destino = aba[1];
            add(new Aba(aba[0], destino.equals(ativa), () -> nav.ir(destino)));
        }
    }

    private static class Aba extends JButton {
        private final boolean ativa;

        Aba(String texto, boolean ativa, Runnable acao) {
            super(texto);
            this.ativa = ativa;
            setFont(Tema.fonte(ativa ? Font.BOLD : Font.PLAIN, 12f));
            setForeground(ativa ? Tema.AZUL : Tema.TEXTO_SUAVE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setPreferredSize(new Dimension(80, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> acao.run());
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (ativa) {
                g.setColor(Tema.AZUL);
                g.fillRect(8, getHeight() - 3, getWidth() - 16, 3);
            }
        }
    }
}
