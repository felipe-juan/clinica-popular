package clinicapopular.ui;

import clinicapopular.dados.Paciente;
import clinicapopular.dados.Prioridade;
import clinicapopular.dados.Senha;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Cursor;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public final class Componentes {
    private Componentes() {
    }

    public static JLabel texto(String conteudo, float tamanho, int estilo, Color cor) {
        JLabel rotulo = new JLabel(conteudo);
        rotulo.setFont(Tema.fonte(estilo, tamanho));
        rotulo.setForeground(cor);
        return rotulo;
    }

    public static JLabel secao(String conteudo) {
        JLabel rotulo = texto(conteudo.toUpperCase(), 11f, Font.BOLD, Tema.TEXTO_SUAVE);
        rotulo.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        return rotulo;
    }

    public static JPanel direita(Component... itens) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        painel.setOpaque(false);
        for (Component item : itens) {
            painel.add(item);
        }
        return painel;
    }

    public static JPanel esquerda(Component... itens) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        painel.setOpaque(false);
        for (Component item : itens) {
            painel.add(item);
        }
        return painel;
    }

    public static JPanel colunas(int quantidade, int espaco, Component... itens) {
        JPanel painel = new JPanel(new GridLayout(1, quantidade, espaco, 0));
        painel.setOpaque(false);
        for (Component item : itens) {
            painel.add(item);
        }
        return painel;
    }

    public static JComponent campoComRotulo(String rotulo, JComponent campo) {
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        painel.setOpaque(false);
        painel.add(texto(rotulo.toUpperCase(), 10.5f, Font.BOLD, Tema.TEXTO_SUAVE), BorderLayout.NORTH);
        painel.add(campo, BorderLayout.CENTER);
        return painel;
    }

    public static JComponent avatar(Paciente paciente, int tamanho) {
        return new Avatar(Formato.inicial(paciente), tamanho);
    }

    public static Chip chipPrioridade(Prioridade prioridade) {
        return new Chip("● " + prioridade.getRotulo(), Tema.corFundo(prioridade), Tema.corTexto(prioridade));
    }

    public static JComponent estatistica(String valor, String rotulo, Color corValor, Color fundo) {
        PainelArredondado cartao = new PainelArredondado(fundo, fundo == Tema.BRANCO ? Tema.BORDA : null, 14);
        cartao.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
        JLabel numero = texto(valor, 24f, Font.BOLD, corValor);
        numero.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel legenda = texto(rotulo, 11f, Font.PLAIN, Tema.TEXTO_SUAVE);
        legenda.setHorizontalAlignment(SwingConstants.CENTER);
        cartao.add(numero, BorderLayout.CENTER);
        cartao.add(legenda, BorderLayout.SOUTH);
        return cartao;
    }

    public static JComponent caixaInfo(String rotulo, JComponent valor) {
        PainelArredondado caixa = new PainelArredondado(new Color(0xF4F6FB), null, 10);
        caixa.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        caixa.add(texto(rotulo, 10.5f, Font.PLAIN, Tema.TEXTO_SUAVE), BorderLayout.NORTH);
        JPanel meio = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 3));
        meio.setOpaque(false);
        meio.add(valor);
        caixa.add(meio, BorderLayout.CENTER);
        return caixa;
    }

    public static JComponent caixaInfo(String rotulo, String valor) {
        return caixaInfo(rotulo, texto(valor, 13f, Font.BOLD, Tema.TEXTO));
    }

    public static JComponent linhaPaciente(Paciente paciente, boolean mostrarTelefone) {
        PainelArredondado linha = new PainelArredondado(Tema.BRANCO, Tema.BORDA, 14);
        linha.setLayout(new BorderLayout(10, 0));
        linha.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 12));
        linha.add(avatar(paciente, 36), BorderLayout.WEST);
        Pilha centro = new Pilha();
        centro.adicionar(texto(paciente.getNome(), 13f, Font.BOLD, Tema.TEXTO));
        centro.adicionar(texto(paciente.getCpf() + " · " + Formato.anos(paciente), 11f, Font.PLAIN, Tema.TEXTO_SUAVE),
                1);
        linha.add(centro, BorderLayout.CENTER);
        if (mostrarTelefone) {
            linha.add(texto(paciente.getTelefone(), 11f, Font.PLAIN, Tema.TEXTO_SUAVE), BorderLayout.EAST);
        }
        return linha;
    }

    public static JComponent linhaSenha(Senha senha, String distintivo, String detalhe, String lateral) {
        PainelArredondado linha = new PainelArredondado(Tema.BRANCO, Tema.BORDA, 14);
        linha.setLayout(new BorderLayout(10, 0));
        linha.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 12));
        Prioridade p = senha.getPrioridade();
        Chip selo = new Chip(distintivo, Tema.corFundo(p), Tema.corTexto(p), 12f, 7, 8);
        JPanel moldura = new JPanel(new BorderLayout());
        moldura.setOpaque(false);
        moldura.setPreferredSize(new Dimension(52, 34));
        moldura.add(selo, BorderLayout.CENTER);
        linha.add(moldura, BorderLayout.WEST);
        Pilha centro = new Pilha();
        centro.adicionar(texto(senha.getPaciente().getNome(), 13f, Font.BOLD, Tema.TEXTO));
        centro.adicionar(texto(detalhe, 11f, Font.PLAIN, Tema.TEXTO_SUAVE), 1);
        linha.add(centro, BorderLayout.CENTER);
        Pilha lado = new Pilha();
        lado.adicionar(direita(chipPrioridade(p)));
        if (lateral != null) {
            JLabel posicao = texto(lateral, 10.5f, Font.PLAIN, Tema.TEXTO_SUAVE);
            posicao.setHorizontalAlignment(SwingConstants.RIGHT);
            lado.adicionar(posicao, 2);
        }
        linha.add(lado, BorderLayout.EAST);
        return linha;
    }

    public static JButton link(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(Tema.fonte(Font.BOLD, 11.5f));
        botao.setForeground(cor);
        botao.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        botao.setContentAreaFilled(false);
        botao.setFocusPainted(false);
        botao.setOpaque(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return botao;
    }

    public static void tornarClicavel(PainelArredondado painel, Runnable acao) {
        painel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        final Color original = painel.getBackground();
        painel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                acao.run();
            }

            public void mouseEntered(MouseEvent e) {
                painel.setBackground(new Color(0xF0F4FF));
                painel.setCorBorda(Tema.AZUL);
            }

            public void mouseExited(MouseEvent e) {
                painel.setBackground(original);
                painel.setCorBorda(Tema.BORDA);
            }
        });
    }
}
