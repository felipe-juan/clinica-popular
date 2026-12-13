package clinicapopular.demo;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/** Lado direito da janela do modo demo: quem fala, código real, camadas, terminal e legenda. */
public class PainelLateral extends JPanel {
    static final Color FUNDO = new Color(0x0F172A);
    static final Color CARTAO = new Color(0x1E293B);
    static final Color LINHA = new Color(0x334155);
    static final Color TEXTO = new Color(0xE2E8F0);
    static final Color SUAVE = new Color(0x94A3B8);

    /** Integrante do grupo e a parte que ele apresenta. */
    public static class Pessoa {
        final String nome;
        final String funcao;
        final String historia;
        final String horas;
        final String[] subtarefas;
        final Color cor;

        Pessoa(String nome, String funcao, String historia, String horas, Color cor, String... subtarefas) {
            this.nome = nome;
            this.funcao = funcao;
            this.historia = historia;
            this.horas = horas;
            this.cor = cor;
            this.subtarefas = subtarefas;
        }
    }

    private Pessoa pessoa;
    private final JPanel cabecalho = new JPanel(null) {
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(CARTAO);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            if (pessoa == null) {
                g.dispose();
                return;
            }
            g.setColor(pessoa.cor);
            g.fillOval(16, 16, 58, 58);
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
            String inicial = pessoa.nome.substring(0, 1);
            int w = g.getFontMetrics().stringWidth(inicial);
            g.drawString(inicial, 45 - w / 2, 56);
            g.setColor(TEXTO);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            g.drawString(pessoa.nome + "  ·  " + pessoa.funcao, 90, 34);
            g.setColor(SUAVE);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            g.drawString(pessoa.historia + "  ·  " + pessoa.horas + " no Jira", 90, 56);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            int col = (getWidth() - 100) / 2;
            for (int i = 0; i < pessoa.subtarefas.length; i++) {
                int x = 90 + (i % 2) * col;
                int y = 80 + (i / 2) * 20;
                g.setColor(new Color(0x4ADE80));
                g.drawString("✔", x, y);
                g.setColor(TEXTO);
                g.drawString(pessoa.subtarefas[i], x + 18, y);
            }
            g.dispose();
        }
    };

    private final CardLayout cartoes = new CardLayout();
    private final JPanel centro = new JPanel(cartoes);
    private final Codigo codigo = new Codigo();
    private final Camadas camadas = new Camadas();
    private final JTextArea terminal = new JTextArea();
    private final JLabel titulo = new JLabel();
    private final JLabel fim = new JLabel();
    private final JLabel chip = new JLabel(" ");
    private final JLabel legenda = new JLabel(" ");
    private final JLabel relogio = new JLabel("00:00", SwingConstants.RIGHT);
    private String ultimoHtml = "";

    public PainelLateral() {
        super(new BorderLayout(0, 10));
        setBackground(FUNDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        cabecalho.setOpaque(false);
        cabecalho.setPreferredSize(new Dimension(100, 130));
        cabecalho.setVisible(false);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(cabecalho, BorderLayout.CENTER);
        relogio.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        relogio.setForeground(SUAVE);
        topo.add(relogio, BorderLayout.NORTH);
        add(topo, BorderLayout.NORTH);

        terminal.setEditable(false);
        terminal.setBackground(new Color(0x0B1220));
        terminal.setForeground(new Color(0xD1FAE5));
        terminal.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        terminal.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        JScrollPane rolagemTerminal = new JScrollPane(terminal);
        rolagemTerminal.setBorder(BorderFactory.createLineBorder(LINHA));

        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setForeground(TEXTO);
        fim.setHorizontalAlignment(SwingConstants.CENTER);
        fim.setForeground(TEXTO);

        centro.setOpaque(false);
        centro.add(titulo, "titulo");
        centro.add(camadas, "camadas");
        centro.add(codigo, "codigo");
        centro.add(rolagemTerminal, "terminal");
        centro.add(fim, "fim");
        add(centro, BorderLayout.CENTER);

        JPanel baixo = new JPanel(new BorderLayout(0, 6)) {
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(CARTAO);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g.dispose();
            }
        };
        baixo.setOpaque(false);
        baixo.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        baixo.setPreferredSize(new Dimension(100, 150));
        chip.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        chip.setForeground(SUAVE);
        legenda.setVerticalAlignment(SwingConstants.TOP);
        legenda.setPreferredSize(new Dimension(10, 10));
        legenda.setMinimumSize(new Dimension(10, 10));
        baixo.add(chip, BorderLayout.NORTH);
        baixo.add(legenda, BorderLayout.CENTER);
        add(baixo, BorderLayout.SOUTH);

        mostrarTitulo();
    }

    // ---------- cabeçalho e cartões ----------

    public void apresentador(Pessoa p) {
        pessoa = p;
        cabecalho.setVisible(p != null);
        cabecalho.repaint();
    }

    public void atualizarRelogio(double virtualMs) {
        long s = (long) (virtualMs / 1000);
        relogio.setText(String.format("%02d:%02d", s / 60, s % 60));
    }

    public void mostrarTitulo() {
        titulo.setText("<html><div style='text-align:center;width:640px'>"
                + "<div style='font-size:15px;color:#93C5FD;letter-spacing:3px'>IFBA · BACHARELADO EM SISTEMAS DE INFORMAÇÃO</div>"
                + "<div style='font-size:38px;font-weight:bold;margin-top:18px'>Clínica Popular</div>"
                + "<div style='font-size:22px;margin-top:6px'>Sistema de Gerenciamento de Fila de Atendimento</div>"
                + "<div style='font-size:15px;color:#94A3B8;margin-top:26px'>Estruturas de Dados · Unidade 2 · Implementação da aplicação</div>"
                + "<div style='font-size:16px;margin-top:30px;line-height:1.7'>"
                + "<span style='color:#60A5FA'>Felipe</span> — Recepção &nbsp;·&nbsp; "
                + "<span style='color:#4ADE80'>Vanderson</span> — Enfermagem<br>"
                + "<span style='color:#C084FC'>Débora</span> — Médico &nbsp;·&nbsp; "
                + "<span style='color:#FB923C'>Vinícius</span> — Administrador</div></div></html>");
        cartoes.show(centro, "titulo");
    }

    public void mostrarFim() {
        fim.setText("<html><div style='width:660px'>"
                + "<div style='font-size:26px;font-weight:bold;text-align:center'>Entrega da Unidade 2</div>"
                + "<table style='margin-top:22px;font-size:17px' cellpadding='7'>"
                + "<tr><td style='color:#4ADE80'>✔</td><td><b>Código-fonte</b> — camadas de dados, regras de negócio e telas</td></tr>"
                + "<tr><td style='color:#4ADE80'>✔</td><td><b>ClinicaPopular.jar</b> — executável</td></tr>"
                + "<tr><td style='color:#4ADE80'>✔</td><td><b>compilar / testar</b> — 37 verificações automáticas</td></tr>"
                + "<tr><td style='color:#4ADE80'>✔</td><td><b>Relatório em PDF</b> — capítulos 1 a 6 + apêndices</td></tr></table>"
                + "<div style='margin-top:20px;font-size:17px;text-align:center;color:#CBD5E1'>"
                + "38 horas no Jira: "
                + "<span style='color:#60A5FA'>Felipe 9</span> · <span style='color:#4ADE80'>Vanderson 9</span> · "
                + "<span style='color:#C084FC'>Débora 10</span> · <span style='color:#FB923C'>Vinícius 10</span></div>"
                + "<div style='margin-top:26px;font-size:20px;text-align:center;color:#93C5FD'>Obrigado, professor!</div></div></html>");
        cartoes.show(centro, "fim");
    }

    public void mostrarCamadas(boolean ui, boolean negocio, boolean dados) {
        camadas.definir(ui, negocio, dados);
        cartoes.show(centro, "camadas");
    }

    public void mostrarCodigo(String arquivo, String descricao, String[] assinaturas) {
        codigo.mostrar(arquivo, descricao, assinaturas);
        cartoes.show(centro, "codigo");
    }

    public void destacar(String trecho) {
        codigo.destacar(trecho);
    }

    // ---------- terminal ----------

    public void mostrarTerminal() {
        terminal.setText("");
        cartoes.show(centro, "terminal");
    }

    public void escreverTerminal(String texto) {
        terminal.append(texto);
        terminal.setCaretPosition(terminal.getDocument().getLength());
    }

    // ---------- legenda ----------

    public void legenda(String quem, Color cor, String[] palavras, int acesas) {
        int largura = Math.max(400, getWidth() - 24 - 32 - 60);
        StringBuilder html = new StringBuilder("<html><body style='width:" + largura + "px'><span style='font-size:18px'>");
        for (int i = 0; i < palavras.length; i++) {
            html.append(i < acesas ? "<span style='color:#F8FAFC'>" : "<span style='color:#64748B'>");
            html.append(palavras[i].replace("&", "&amp;").replace("<", "&lt;")).append(" </span>");
        }
        html.append("</span></body></html>");
        String h = html.toString();
        if (!h.equals(ultimoHtml)) {
            ultimoHtml = h;
            legenda.setText(h);
        }
        chip.setText(quem);
        chip.setForeground(cor);
    }

    // =====================================================================
    //  Camadas
    // =====================================================================

    private static class Camadas extends JComponent {
        private boolean ui;
        private boolean negocio;
        private boolean dados;

        void definir(boolean ui, boolean negocio, boolean dados) {
            this.ui = ui;
            this.negocio = negocio;
            this.dados = dados;
            repaint();
        }

        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = Math.min(getWidth() - 40, 700);
            int x = (getWidth() - w) / 2;
            int h = Math.min((getHeight() - 60) / 3, 120);
            int total = 3 * h + 2 * 30;
            int y0 = (getHeight() - total) / 2;
            caixa(g, x, y0, w, h, ui, new Color(0x2563EB), "Interface com o usuário",
                    "13 telas Swing · JanelaPrincipal · TelaBase · Navegador");
            seta(g, getWidth() / 2, y0 + h, 30);
            caixa(g, x, y0 + h + 30, w, h, negocio, new Color(0x9333EA), "Regras de negócio",
                    "Clinica · Validador · RegraNegocioException");
            seta(g, getWidth() / 2, y0 + 2 * h + 30, 30);
            caixa(g, x, y0 + 2 * h + 60, w, h, dados, new Color(0x16A34A), "Camada de dados",
                    "Paciente · Senha · Prioridade · ArrayList · FilaPrioridade · Stack");
            g.dispose();
        }

        private void caixa(Graphics2D g, int x, int y, int w, int h, boolean ativa, Color cor, String t, String s) {
            g.setColor(ativa ? new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 60) : CARTAO);
            g.fillRoundRect(x, y, w, h, 20, 20);
            g.setColor(ativa ? cor : LINHA);
            g.setStroke(new BasicStroke(ativa ? 3f : 1.5f));
            g.drawRoundRect(x, y, w, h, 20, 20);
            g.setColor(ativa ? Color.WHITE : SUAVE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            g.drawString(t, x + 24, y + h / 2 - 4);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            g.setColor(ativa ? new Color(0xE2E8F0) : new Color(0x64748B));
            g.drawString(s, x + 24, y + h / 2 + 24);
        }

        private void seta(Graphics2D g, int cx, int y, int h) {
            g.setColor(LINHA);
            g.setStroke(new BasicStroke(2.5f));
            g.drawLine(cx, y + 3, cx, y + h - 3);
            g.drawLine(cx, y + h - 3, cx - 6, y + h - 11);
            g.drawLine(cx, y + h - 3, cx + 6, y + h - 11);
        }
    }

    // =====================================================================
    //  Visualizador de código (o código-fonte real do projeto)
    // =====================================================================

    private static class Codigo extends JPanel {
        private static final String[] PALAVRAS = { "abstract", "boolean", "break", "case", "catch", "class", "continue",
                "else", "extends", "false", "final", "for", "if", "implements", "import", "instanceof", "int", "new",
                "null", "package", "private", "protected", "public", "return", "static", "this", "throw", "throws",
                "true", "try", "void", "while", "double", "long", "char", "interface", "enum" };
        private static final Pattern TOKENS = Pattern.compile(
                "(?<c>//.*)|(?<s>\"(\\\\.|[^\"\\\\])*\")|(?<n>\\b\\d+\\b)|(?<w>\\b[A-Za-z_][A-Za-z_0-9]*\\b)");

        private final JLabel arquivo = new JLabel();
        private final JLabel descricao = new JLabel();
        private final JTextPane texto = new JTextPane();
        private final JScrollPane rolagem = new JScrollPane(texto);
        private final List<String> linhas = new ArrayList<String>();
        private final List<Integer> inicios = new ArrayList<Integer>();
        private Object marca;
        private Timer rolando;

        Codigo() {
            super(new BorderLayout());
            setBackground(new Color(0x1E1E1E));
            setBorder(BorderFactory.createLineBorder(LINHA));
            JPanel barra = new JPanel(new BorderLayout());
            barra.setBackground(new Color(0x252526));
            barra.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
            arquivo.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
            arquivo.setForeground(new Color(0x93C5FD));
            descricao.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            descricao.setForeground(SUAVE);
            barra.add(arquivo, BorderLayout.WEST);
            barra.add(descricao, BorderLayout.EAST);
            add(barra, BorderLayout.NORTH);
            texto.setEditable(false);
            texto.setBackground(new Color(0x1E1E1E));
            texto.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
            texto.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            rolagem.setBorder(null);
            rolagem.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
            rolagem.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            add(rolagem, BorderLayout.CENTER);
        }

        void mostrar(String nomeArquivo, String desc, String[] assinaturas) {
            arquivo.setText(nomeArquivo + ".java");
            descricao.setText(desc);
            List<String> fonte = lerFonte(nomeArquivo);
            linhas.clear();
            List<Integer> numeros = new ArrayList<Integer>();
            for (int a = 0; a < assinaturas.length; a++) {
                int ini = -1;
                for (int i = 0; i < fonte.size(); i++) {
                    String l = fonte.get(i);
                    if (l.contains(assinaturas[a]) && !l.trim().startsWith("//") && l.trim().matches("^(public|private|protected).*")) {
                        ini = i;
                        break;
                    }
                }
                if (ini < 0) {
                    linhas.add("// (método não encontrado: " + assinaturas[a] + ")");
                    numeros.add(0);
                    continue;
                }
                int nivel = 0;
                boolean abriu = false;
                for (int i = ini; i < fonte.size(); i++) {
                    String l = fonte.get(i);
                    linhas.add(l);
                    numeros.add(i + 1);
                    for (int k = 0; k < l.length(); k++) {
                        char ch = l.charAt(k);
                        if (ch == '{') {
                            nivel++;
                            abriu = true;
                        } else if (ch == '}') {
                            nivel--;
                        }
                    }
                    if (abriu && nivel == 0) {
                        break;
                    }
                }
                if (a < assinaturas.length - 1) {
                    linhas.add("");
                    numeros.add(-1);
                }
            }
            StyledDocument doc = texto.getStyledDocument();
            texto.getHighlighter().removeAllHighlights();
            marca = null;
            inicios.clear();
            try {
                doc.remove(0, doc.getLength());
                for (int i = 0; i < linhas.size(); i++) {
                    inicios.add(doc.getLength());
                    String num = numeros.get(i) > 0 ? String.format("%3d  ", numeros.get(i)) : "     ";
                    doc.insertString(doc.getLength(), num, estilo(new Color(0x6E7681)));
                    colorir(doc, linhas.get(i));
                    doc.insertString(doc.getLength(), "\n", estilo(Color.WHITE));
                }
            } catch (BadLocationException e) {
                throw new IllegalStateException(e);
            }
            rolagem.getViewport().setViewPosition(new java.awt.Point(0, 0));
        }

        private void colorir(StyledDocument doc, String linha) throws BadLocationException {
            Matcher m = TOKENS.matcher(linha);
            int pos = 0;
            while (m.find()) {
                if (m.start() > pos) {
                    doc.insertString(doc.getLength(), linha.substring(pos, m.start()), estilo(new Color(0xD4D4D4)));
                }
                String t = m.group();
                Color cor = new Color(0xD4D4D4);
                if (m.group("c") != null) {
                    cor = new Color(0x6A9955);
                } else if (m.group("s") != null) {
                    cor = new Color(0xCE9178);
                } else if (m.group("n") != null) {
                    cor = new Color(0xB5CEA8);
                } else if (m.group("w") != null) {
                    if (java.util.Arrays.asList(PALAVRAS).contains(t)) {
                        cor = new Color(0x569CD6);
                    } else if (Character.isUpperCase(t.charAt(0))) {
                        cor = new Color(0x4EC9B0);
                    }
                }
                doc.insertString(doc.getLength(), t, estilo(cor));
                pos = m.end();
            }
            if (pos < linha.length()) {
                doc.insertString(doc.getLength(), linha.substring(pos), estilo(new Color(0xD4D4D4)));
            }
        }

        private SimpleAttributeSet estilo(Color cor) {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setForeground(a, cor);
            StyleConstants.setFontFamily(a, Font.MONOSPACED);
            StyleConstants.setFontSize(a, 15);
            return a;
        }

        void destacar(String trecho) {
            int alvo = -1;
            for (int i = 0; i < linhas.size(); i++) {
                if (linhas.get(i).contains(trecho)) {
                    alvo = i;
                    break;
                }
            }
            if (alvo < 0) {
                return;
            }
            try {
                if (marca != null) {
                    texto.getHighlighter().removeHighlight(marca);
                }
                int ini = inicios.get(alvo);
                int fimLinha = alvo + 1 < inicios.size() ? inicios.get(alvo + 1) - 1 : texto.getDocument().getLength();
                marca = texto.getHighlighter().addHighlight(ini, Math.max(ini + 1, fimLinha), new Highlighter.HighlightPainter() {
                    public void paint(Graphics g, int p0, int p1, java.awt.Shape bounds, javax.swing.text.JTextComponent c) {
                        try {
                            Rectangle r0 = c.modelToView(p0);
                            Rectangle r1 = c.modelToView(Math.max(p0, p1 - 1));
                            g.setColor(new Color(250, 204, 21, 55));
                            g.fillRect(0, r0.y, c.getWidth(), r1.y + r1.height - r0.y);
                            g.setColor(new Color(250, 204, 21, 200));
                            g.fillRect(0, r0.y, 4, r1.y + r1.height - r0.y);
                        } catch (BadLocationException e) {
                            // linha fora da área visível
                        }
                    }
                });
                rolarPara(ini);
            } catch (BadLocationException e) {
                // ignora
            }
        }

        private void rolarPara(int posicao) throws BadLocationException {
            Rectangle r = texto.modelToView(posicao);
            final JViewport vp = rolagem.getViewport();
            int maximo = Math.max(0, texto.getPreferredSize().height - vp.getHeight());
            final int destino = Math.max(0, Math.min(maximo, r.y - vp.getHeight() / 2 + r.height / 2));
            final int origem = vp.getViewPosition().y;
            if (rolando != null) {
                rolando.stop();
            }
            final int[] passo = { 0 };
            rolando = new Timer(16, null);
            rolando.addActionListener(e -> {
                passo[0]++;
                double t = Math.min(1.0, passo[0] / 14.0);
                double suave = t * t * (3 - 2 * t);
                vp.setViewPosition(new java.awt.Point(0, (int) (origem + (destino - origem) * suave)));
                if (t >= 1.0) {
                    rolando.stop();
                }
            });
            rolando.start();
        }

        private static List<String> lerFonte(String nome) {
            List<String> saida = new ArrayList<String>();
            try {
                InputStream in = PainelLateral.class.getResourceAsStream("/fontes/" + nome + ".java");
                if (in == null) {
                    File achado = procurar(new File("src"), nome + ".java");
                    if (achado == null) {
                        saida.add("// fonte de " + nome + " não encontrada");
                        return saida;
                    }
                    in = new java.io.FileInputStream(achado);
                }
                BufferedReader br = new BufferedReader(new InputStreamReader(in, Charset.forName("UTF-8")));
                String l;
                while ((l = br.readLine()) != null) {
                    saida.add(l);
                }
                br.close();
            } catch (java.io.IOException e) {
                saida.add("// erro ao ler " + nome);
            }
            return saida;
        }

        private static File procurar(File dir, String nome) {
            File[] filhos = dir.listFiles();
            if (filhos == null) {
                return null;
            }
            for (File f : filhos) {
                if (f.isDirectory()) {
                    File r = procurar(f, nome);
                    if (r != null) {
                        return r;
                    }
                } else if (f.getName().equals(nome)) {
                    return f;
                }
            }
            return null;
        }
    }
}
