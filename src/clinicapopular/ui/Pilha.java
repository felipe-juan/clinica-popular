package clinicapopular.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

public class Pilha extends JPanel implements Scrollable {
    private final JPanel interno = new JPanel(new GridBagLayout());
    private int linha = 0;

    public Pilha() {
        super(new BorderLayout());
        setOpaque(false);
        interno.setOpaque(false);
        add(interno, BorderLayout.NORTH);
    }

    public Pilha adicionar(Component componente, int espacoAntes) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = linha++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;
        c.insets = new Insets(espacoAntes, 0, 0, 0);
        interno.add(componente, c);
        return this;
    }

    public Pilha adicionar(Component componente) {
        return adicionar(componente, 0);
    }

    public void limpar() {
        interno.removeAll();
        linha = 0;
    }

    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    public int getScrollableUnitIncrement(Rectangle visivel, int orientacao, int direcao) {
        return 16;
    }

    public int getScrollableBlockIncrement(Rectangle visivel, int orientacao, int direcao) {
        return Math.max(visivel.height - 32, 16);
    }

    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
