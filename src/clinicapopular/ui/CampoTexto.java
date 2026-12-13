package clinicapopular.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.text.AbstractDocument;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class CampoTexto extends JTextField {
    public enum Mascara {
        NENHUMA, CPF, TELEFONE, NUMERO
    }

    private final String dica;
    private final Border bordaNormal = criarBorda(Tema.BORDA);
    private final Border bordaFoco = criarBorda(Tema.AZUL);

    public CampoTexto(String dica, Mascara mascara) {
        this.dica = dica;
        setFont(Tema.fonte(Font.PLAIN, 14f));
        setForeground(Tema.TEXTO);
        setBorder(bordaNormal);
        setCaretColor(Tema.AZUL);
        if (mascara != Mascara.NENHUMA) {
            ((AbstractDocument) getDocument()).setDocumentFilter(new FiltroMascara(mascara));
        }
        addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                setBorder(bordaFoco);
            }

            public void focusLost(FocusEvent e) {
                setBorder(bordaNormal);
            }
        });
    }

    private static Border criarBorda(Color cor) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(cor, 1, true),
                BorderFactory.createEmptyBorder(9, 11, 9, 11));
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && dica != null && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(0xA3ADBF));
            g2.setFont(getFont());
            int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(dica, getInsets().left, y);
            g2.dispose();
        }
    }

    private static class FiltroMascara extends DocumentFilter {
        private final Mascara mascara;

        FiltroMascara(Mascara mascara) {
            this.mascara = mascara;
        }

        public void insertString(FilterBypass fb, int offset, String texto, javax.swing.text.AttributeSet a)
                throws BadLocationException {
            replace(fb, offset, 0, texto, a);
        }

        public void remove(FilterBypass fb, int offset, int tamanho) throws BadLocationException {
            replace(fb, offset, tamanho, "", null);
        }

        public void replace(FilterBypass fb, int offset, int tamanho, String texto, javax.swing.text.AttributeSet a)
                throws BadLocationException {
            String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String novo = atual.substring(0, offset) + (texto == null ? "" : texto) + atual.substring(offset + tamanho);
            StringBuilder digitos = new StringBuilder();
            for (int i = 0; i < novo.length(); i++) {
                if (Character.isDigit(novo.charAt(i))) {
                    digitos.append(novo.charAt(i));
                }
            }
            int maximo = mascara == Mascara.CPF ? 11 : mascara == Mascara.TELEFONE ? 11 : 3;
            if (digitos.length() > maximo) {
                digitos.setLength(maximo);
            }
            String formatado = formatar(digitos.toString());
            fb.replace(0, fb.getDocument().getLength(), formatado, a);
        }

        private String formatar(String d) {
            StringBuilder s = new StringBuilder();
            if (mascara == Mascara.CPF) {
                for (int i = 0; i < d.length(); i++) {
                    if (i == 3 || i == 6) {
                        s.append('.');
                    } else if (i == 9) {
                        s.append('-');
                    }
                    s.append(d.charAt(i));
                }
            } else if (mascara == Mascara.TELEFONE) {
                for (int i = 0; i < d.length(); i++) {
                    if (i == 0) {
                        s.append('(');
                    } else if (i == 2) {
                        s.append(") ");
                    } else if (i == (d.length() == 11 ? 7 : 6) && i > 2) {
                        s.append('-');
                    }
                    s.append(d.charAt(i));
                }
            } else {
                s.append(d);
            }
            return s.toString();
        }
    }
}
