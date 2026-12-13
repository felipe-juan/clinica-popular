package clinicapopular.demo;

import clinicapopular.dados.Paciente;
import clinicapopular.dados.Prioridade;
import clinicapopular.demo.PainelLateral.Pessoa;
import clinicapopular.negocio.Clinica;
import clinicapopular.negocio.DadosExemplo;
import clinicapopular.ui.JanelaPrincipal;
import clinicapopular.ui.PainelArredondado;
import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Modo de demonstração: o programa roda sozinho, com um cursor simulado, passando por todas as
 * partes do roteiro do vídeo (Recepção, Enfermagem, Médico e Administrador).
 *
 * Uso: java -jar ClinicaPopular.jar --demo [--parte=N] [--so] [--velocidade=X]
 * Teclas: ESPAÇO pausa/continua, ESC encerra.
 */
public final class ModoDemo {
    // ---------------------------------------------------------------- integrantes
    private static final Pessoa FELIPE = new Pessoa("Felipe", "Recepção", "US01 · Cadastrar e consultar pacientes",
            "9 h", new Color(0x3B82F6), "Classe Paciente", "Cadastro com ArrayList", "Busca por CPF",
            "Menu de recepção (REC-01 a REC-03)");
    private static final Pessoa VANDERSON = new Pessoa("Vanderson", "Enfermagem", "US02 · Classificar e gerar a senha",
            "9 h", new Color(0x22C55E), "Enum Prioridade", "Classe Senha", "Fila de prioridade (inserção ordenada)",
            "Telas ENF-01 a ENF-03");
    private static final Pessoa DEBORA = new Pessoa("Débora", "Médico", "US03 · Chamar e finalizar o atendimento",
            "10 h", new Color(0xA855F7), "Chamar o próximo paciente", "Finalizar o atendimento",
            "Histórico com pilha (Stack)", "Telas MED-01 e MED-02");
    private static final Pessoa VINICIUS = new Pessoa("Vinícius", "Administrador", "US04 · Consultar dados e histórico",
            "10 h", new Color(0xF97316), "Listagem de pacientes", "Listagem do histórico", "Integração dos perfis",
            "Relatório");

    // ---------------------------------------------------------------- estado
    private final Clinica clinica = new Clinica();
    private JanelaPrincipal janela;
    private JPanel areaApp;
    private PainelLateral lateral;
    private CamadaCursor cursor;
    private final Relogio relogio;
    private final double msPorPalavra;
    private final int parteInicial;
    private final boolean soUmaParte;

    private final List<Fragmento> fragmentos = new ArrayList<Fragmento>();
    private final List<Tarefa> tarefas = new ArrayList<Tarefa>();
    private double fimFala;
    private volatile boolean encerrar;

    // ---------------------------------------------------------------- relógio virtual
    /** Tempo do roteiro. "escala" são milissegundos reais por milissegundo de roteiro (1 = tempo real). */
    private static final class Relogio {
        final double escala;
        final long t0 = System.nanoTime();
        long pausaTotal;
        long pausaIni;
        volatile boolean pausado;
        double cursor;

        Relogio(double escala) {
            this.escala = escala;
        }

        synchronized double agora() {
            long n = pausado ? pausaIni : System.nanoTime();
            return (n - t0 - pausaTotal) / 1e6 / escala;
        }

        synchronized void alternarPausa() {
            if (pausado) {
                pausaTotal += System.nanoTime() - pausaIni;
                pausado = false;
            } else {
                pausaIni = System.nanoTime();
                pausado = true;
            }
        }

        void avancar(double ms) {
            cursor += ms;
            esperarAte(cursor);
        }

        void esperarAte(double alvo) {
            while (true) {
                double a = agora();
                if (a >= alvo) {
                    return;
                }
                long real = (long) Math.max(1, Math.min(25, (alvo - a) * escala));
                try {
                    Thread.sleep(real);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    private static final class Fragmento {
        double ini;
        double fim;
        String quem;
        Color cor;
        String[] palavras;
    }

    private static final class Tarefa {
        final double quando;
        final Runnable acao;

        Tarefa(double quando, Runnable acao) {
            this.quando = quando;
            this.acao = acao;
        }
    }

    private ModoDemo(double velocidade, int parte, boolean so) {
        this.relogio = new Relogio(velocidade);
        this.msPorPalavra = 760;
        this.parteInicial = parte;
        this.soUmaParte = so;
    }

    // ---------------------------------------------------------------- inicialização
    public static void iniciar(String[] args) {
        double velocidade = 1.0;
        int parte = 1;
        boolean so = false;
        for (String a : args) {
            if (a.startsWith("--velocidade=")) {
                // 2 = o dobro da velocidade (útil só para testes); 0.5 = metade
                velocidade = 1.0 / Double.parseDouble(a.substring(13).replace(',', '.'));
            } else if (a.startsWith("--parte=")) {
                parte = Integer.parseInt(a.substring(8));
            } else if (a.equals("--so")) {
                so = true;
            }
        }
        final ModoDemo demo = new ModoDemo(velocidade, parte, so);
        try {
            SwingUtilities.invokeAndWait(new Runnable() {
                public void run() {
                    demo.montarJanela();
                }
            });
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    demo.executar();
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
        }, "roteiro-demo");
        t.setDaemon(true);
        t.start();
    }

    private void montarJanela() {
        janela = new JanelaPrincipal(clinica);
        Container app = janela.getContentPane();
        areaApp = new JPanel(new BorderLayout());
        areaApp.setPreferredSize(new Dimension(430, 100));
        lateral = new PainelLateral();
        JPanel raiz = new JPanel(new BorderLayout());
        janela.setContentPane(raiz);
        areaApp.add(app, BorderLayout.CENTER);
        raiz.add(areaApp, BorderLayout.WEST);
        raiz.add(lateral, BorderLayout.CENTER);
        cursor = new CamadaCursor();
        janela.setGlassPane(cursor);
        cursor.setVisible(true);

        Dimension tela = Toolkit.getDefaultToolkit().getScreenSize();
        janela.setResizable(true);
        janela.setMinimumSize(new Dimension(900, 600));
        janela.setSize(Math.min(1280, tela.width), Math.min(790, tela.height - 40));
        janela.setLocationRelativeTo(null);
        janela.setTitle("Clínica Popular — Modo demonstração   [ESPAÇO = pausa · ESC = sair]");
        janela.setVisible(true);

        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    System.exit(0);
                } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    relogio.alternarPausa();
                    e.consume();
                    return true;
                }
            }
            return false;
        });

        new Timer(40, e -> atualizarPalco()).start();
    }

    /** Roda na thread de eventos: legenda palavra a palavra, tarefas agendadas e relógio. */
    private void atualizarPalco() {
        double agora = relogio.agora();
        lateral.atualizarRelogio(agora);
        synchronized (tarefas) {
            for (int i = 0; i < tarefas.size(); i++) {
                if (tarefas.get(i).quando <= agora) {
                    Tarefa t = tarefas.remove(i);
                    i--;
                    t.acao.run();
                }
            }
        }
        Fragmento atual = null;
        synchronized (fragmentos) {
            for (Fragmento f : fragmentos) {
                if (f.ini <= agora) {
                    atual = f;
                }
            }
        }
        if (atual != null) {
            double frac = Math.max(0, Math.min(1, (agora - atual.ini) / (atual.fim - atual.ini)));
            int acesas = (int) Math.ceil(frac * atual.palavras.length * 1.05);
            lateral.legenda(atual.quem, atual.cor, atual.palavras, Math.min(acesas, atual.palavras.length));
        }
    }

    // ---------------------------------------------------------------- primitivas do roteiro
    private void edt(Runnable r) {
        try {
            if (SwingUtilities.isEventDispatchThread()) {
                r.run();
            } else {
                SwingUtilities.invokeAndWait(r);
            }
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private void pausa(double ms) {
        relogio.avancar(ms);
    }

    /** Mostra a fala como legenda; o roteiro continua em paralelo (a próxima fala espera esta terminar). */
    private void fala(Pessoa quem, String texto) {
        relogio.esperarAte(fimFala);
        relogio.cursor = Math.max(relogio.cursor, relogio.agora());
        double t = relogio.cursor;
        String[] frases = texto.split("(?<=[.!?:])\\s+");
        List<String> blocos = new ArrayList<String>();
        StringBuilder atual = new StringBuilder();
        for (String f : frases) {
            if (atual.length() > 0 && atual.length() + f.length() > 165) {
                blocos.add(atual.toString());
                atual.setLength(0);
            }
            if (atual.length() > 0) {
                atual.append(' ');
            }
            atual.append(f);
        }
        if (atual.length() > 0) {
            blocos.add(atual.toString());
        }
        synchronized (fragmentos) {
            for (String b : blocos) {
                String[] palavras = b.split("\\s+");
                Fragmento fr = new Fragmento();
                fr.ini = t;
                fr.fim = t + palavras.length * msPorPalavra;
                fr.quem = quem.nome.toUpperCase() + "  ·  " + quem.funcao;
                fr.cor = quem.cor;
                fr.palavras = palavras;
                fragmentos.add(fr);
                t = fr.fim;
            }
        }
        fimFala = t;
    }

    private void agendar(double quando, Runnable r) {
        synchronized (tarefas) {
            tarefas.add(new Tarefa(quando, r));
        }
    }

    private void apresentador(final Pessoa p) {
        edt(new Runnable() {
            public void run() {
                lateral.apresentador(p);
            }
        });
    }

    private void codigo(final String arquivo, final String descricao, final String[] assinaturas, String... destaques) {
        edt(new Runnable() {
            public void run() {
                lateral.mostrarCodigo(arquivo, descricao, assinaturas);
            }
        });
        double ini = relogio.cursor;
        double dur = Math.max(4000, fimFala - ini);
        for (int i = 0; i < destaques.length; i++) {
            final String d = destaques[i];
            agendar(ini + dur * (i + 0.6) / (destaques.length + 0.6), new Runnable() {
                public void run() {
                    lateral.destacar(d);
                }
            });
        }
    }

    private void camadas(final boolean ui, final boolean negocio, final boolean dados) {
        edt(new Runnable() {
            public void run() {
                lateral.mostrarCamadas(ui, negocio, dados);
            }
        });
    }

    // ---------------------------------------------------------------- localizar componentes da tela
    private void coletar(Container c, List<Component> saida) {
        for (Component f : c.getComponents()) {
            if (f.isShowing()) {
                saida.add(f);
            }
            if (f instanceof Container) {
                coletar((Container) f, saida);
            }
        }
    }

    private List<Component> componentes() {
        final List<Component> l = new ArrayList<Component>();
        edt(new Runnable() {
            public void run() {
                coletar(areaApp, l);
            }
        });
        return l;
    }

    private AbstractButton botao(String texto) {
        AbstractButton contem = null;
        for (Component c : componentes()) {
            if (c instanceof AbstractButton) {
                AbstractButton b = (AbstractButton) c;
                if (texto.equals(b.getText())) {
                    return b;
                }
                if (contem == null && b.getText() != null && b.getText().contains(texto)) {
                    contem = b;
                }
            }
        }
        if (contem == null) {
            throw new IllegalStateException("botão não encontrado: " + texto);
        }
        return contem;
    }

    private AbstractButton botaoVoltar() {
        for (Component c : componentes()) {
            if (c instanceof AbstractButton && "Voltar".equals(((AbstractButton) c).getToolTipText())) {
                return (AbstractButton) c;
            }
        }
        throw new IllegalStateException("botão Voltar não encontrado");
    }

    private JLabel rotulo(String texto) {
        JLabel contem = null;
        for (Component c : componentes()) {
            if (c instanceof JLabel) {
                String t = ((JLabel) c).getText();
                if (texto.equals(t)) {
                    return (JLabel) c;
                }
                if (contem == null && t != null && t.contains(texto)) {
                    contem = (JLabel) c;
                }
            }
        }
        if (contem == null) {
            throw new IllegalStateException("texto não encontrado: " + texto);
        }
        return contem;
    }

    private Component cartaoPerfil(String titulo) {
        Component c = rotulo(titulo);
        while (c != null && !(c instanceof PainelArredondado)) {
            c = c.getParent();
        }
        return c;
    }

    private JTextField campo(int indice) {
        List<Component> campos = new ArrayList<Component>();
        for (Component c : componentes()) {
            if (c instanceof JTextField) {
                campos.add(c);
            }
        }
        return (JTextField) campos.get(indice);
    }

    // ---------------------------------------------------------------- movimento do cursor
    private Point centro(Component c) {
        final Point[] p = new Point[1];
        final Component alvo = c;
        edt(new Runnable() {
            public void run() {
                if (alvo instanceof JComponent) {
                    Component pai = alvo.getParent();
                    while (pai != null && !(pai instanceof javax.swing.JViewport)) {
                        pai = pai.getParent();
                    }
                    ((JComponent) alvo).scrollRectToVisible(new java.awt.Rectangle(0, 0, alvo.getWidth(), alvo.getHeight()));
                }
                int x = alvo instanceof JTextField ? Math.min(alvo.getWidth() / 3, 90) : alvo.getWidth() / 2;
                if (alvo instanceof JLabel) {
                    x = Math.min(alvo.getWidth() / 2, 70);
                }
                p[0] = SwingUtilities.convertPoint(alvo, x, alvo.getHeight() / 2, cursor);
            }
        });
        return p[0];
    }

    private void moverPara(Point destino) {
        double x0 = cursor.getXc() < -50 ? 300 : cursor.getXc();
        double y0 = cursor.getYc() < -50 ? 700 : cursor.getYc();
        double dist = Math.hypot(destino.x - x0, destino.y - y0);
        double dur = Math.max(350, Math.min(1100, 300 + dist * 1.1));
        int passos = (int) (dur / 16);
        double base = relogio.cursor;
        for (int i = 1; i <= passos; i++) {
            double t = (double) i / passos;
            double suave = t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
            // pequena curva para o movimento parecer humano
            double curva = Math.sin(Math.PI * t) * Math.min(26, dist * 0.06);
            final double nx = x0 + (destino.x - x0) * suave + curva;
            final double ny = y0 + (destino.y - y0) * suave - curva * 0.6;
            cursor.posicionar(nx, ny);
            relogio.esperarAte(base + dur * i / passos);
        }
        relogio.cursor = base + dur;
        cursor.posicionar(destino.x, destino.y);
    }

    private void apontar(Component c) {
        moverPara(centro(c));
        pausa(900);
    }

    private void clicar(final Component c) {
        moverPara(centro(c));
        pausa(220);
        edt(new Runnable() {
            public void run() {
                cursor.pressionar(true);
                cursor.onda();
                if (c instanceof AbstractButton) {
                    ((AbstractButton) c).getModel().setRollover(true);
                } else if (!(c instanceof JTextField)) {
                    enviarMouse(c, MouseEvent.MOUSE_ENTERED);
                }
            }
        });
        pausa(140);
        edt(new Runnable() {
            public void run() {
                cursor.pressionar(false);
                if (c instanceof AbstractButton) {
                    ((AbstractButton) c).doClick(0);
                } else if (c instanceof JTextField) {
                    c.requestFocusInWindow();
                } else {
                    enviarMouse(c, MouseEvent.MOUSE_PRESSED);
                    enviarMouse(c, MouseEvent.MOUSE_RELEASED);
                    enviarMouse(c, MouseEvent.MOUSE_CLICKED);
                }
            }
        });
        pausa(450);
    }

    private void enviarMouse(Component c, int tipo) {
        MouseEvent e = new MouseEvent(c, tipo, System.currentTimeMillis(), 0, c.getWidth() / 2, c.getHeight() / 2, 1, false,
                MouseEvent.BUTTON1);
        c.dispatchEvent(e);
    }

    private void digitar(int indice, String texto, int msPorTecla) {
        final JTextField f = campo(indice);
        clicar(f);
        for (int i = 0; i < texto.length(); i++) {
            final char ch = texto.charAt(i);
            edt(new Runnable() {
                public void run() {
                    f.setText(f.getText() + ch);
                }
            });
            pausa(msPorTecla + (i % 3) * 12);
        }
        pausa(200);
    }

    private void apagarUltimo(int indice) {
        final JTextField f = campo(indice);
        edt(new Runnable() {
            public void run() {
                String t = f.getText();
                f.setText(t.substring(0, t.length() - 1));
            }
        });
        pausa(250);
    }

    private void clicarBotao(String texto) {
        clicar(botao(texto));
    }

    // ---------------------------------------------------------------- estado silencioso (para --parte=N)
    private void prepararEstado(int parte) {
        if (parte >= 2) {
            DadosExemplo.carregar(clinica);
            Paciente pedro = clinica.cadastrarPaciente("Pedro Henrique Lima", "529.982.247-25", 8, "(71) 99111-2233");
            if (parte >= 3) {
                clinica.gerarSenha(pedro, Prioridade.PRIORITARIO);
            }
            if (parte >= 4) {
                clinica.chamarProximoPaciente();
                clinica.finalizarAtendimentoAtual();
                clinica.chamarProximoPaciente();
                clinica.finalizarAtendimentoAtual();
            }
        }
    }

    // ---------------------------------------------------------------- o roteiro
    private void executar() {
        final int parte = parteInicial;
        edt(new Runnable() {
            public void run() {
                prepararEstado(parte);
                janela.ir(clinicapopular.ui.Telas.PERFIL, null);
            }
        });
        cursor.posicionar(330, 640);
        if (parte <= 1) {
            pausa(10000);
        }
        if (parte <= 1) {
            felipe();
            if (soUmaParte) {
                fim();
                return;
            }
        }
        if (parte <= 2) {
            vanderson();
            if (soUmaParte) {
                fim();
                return;
            }
        }
        if (parte <= 3) {
            debora();
            if (soUmaParte) {
                fim();
                return;
            }
        }
        vinicius();
        fim();
    }

    private void fim() {
        relogio.esperarAte(fimFala);
        pausa(20000);
        final double total = relogio.agora();
        System.out.println(String.format("Demonstração concluída em %02d:%02d.", (long) total / 60000, ((long) total / 1000) % 60));
    }

    private void irParaPerfil() {
        for (int i = 0; i < 4; i++) {
            boolean noPerfil = false;
            for (Component c : componentes()) {
                if (c instanceof JLabel && "Perfil de acesso".equalsIgnoreCase(((JLabel) c).getText())) {
                    noPerfil = true;
                }
            }
            if (noPerfil) {
                return;
            }
            clicar(botaoVoltar());
        }
    }

    // ================= FELIPE =================
    private void felipe() {
        apresentador(FELIPE);
        camadas(false, false, false);
        fala(FELIPE, "Olá, professor. Eu sou o Felipe. Na Unidade 1 a gente projetou o sistema, e agora vamos mostrar ele funcionando. "
                + "A minha parte é a Recepção, a US01: cadastrar e consultar pacientes. Das quatro subtarefas, nove horas no Jira, todas ficaram prontas: "
                + "a classe Paciente, o cadastro com ArrayList, a busca por CPF e o menu de recepção. "
                + "Esse menu era para ser no console e virou as telas gráficas REC-01, REC-02 e REC-03.");
        edt(new Runnable() {
            public void run() {
                lateral.mostrarTitulo();
            }
        });
        apontar(cartaoPerfil("Recepção"));
        pausa(300);
        fala(FELIPE, "Primeiro o código. O Paciente é imutável, só tem getters, e os pacientes ficam num ArrayList dentro da classe Clinica, "
                + "que é a camada de regras de negócio. Este é o método cadastrarPaciente, e é aqui que ficam as validações: nome com só letras, "
                + "CPF com onze dígitos e dígitos verificadores corretos, CPF que não pode se repetir, idade de zero a cento e vinte e telefone com DDD. "
                + "Se qualquer regra falha, o método lança a RegraNegocioException. A tela só mostra a mensagem. "
                + "Quem decide se o dado é válido é a camada de negócio, e não a tela.");
        codigo("Clinica", "camada de regras de negócio", new String[] { "public Paciente cadastrarPaciente(" },
                "private ArrayList<Paciente>", "[\\\\p{L}", "length() != 11", "cpfValido", "buscarPorCpf(cpfDigitos)", "IDADE_MAXIMA)", "telefoneDigitos.length()",
                "throw new RegraNegocioException(\"A idade", "pacientes.add(paciente)");
        fala(FELIPE, "Agora a demonstração. Para ganhar tempo, vou carregar os dados de exemplo. Esse botão é do Vinícius, que explica no final. "
                + "Ele cadastrou quatro pacientes e emitiu três senhas.");
        camadas(true, false, false);
        clicarBotao("Carregar dados de exemplo");
        pausa(3500);
        fala(FELIPE, "Entro em Recepção e vou cadastrar o Pedro Henrique Lima, de 8 anos. "
                + "Reparem que o CPF e o telefone se formatam sozinhos enquanto eu digito, e a idade só aceita número.");
        clicar(cartaoPerfil("Recepção"));
        clicarBotao("Cadastrar novo paciente");
        digitar(0, "Pedro Henrique Lima", 70);
        digitar(1, "52998224726", 110);
        digitar(2, "8", 100);
        digitar(3, "71991112233", 90);
        fala(FELIPE, "Primeiro vou errar o CPF de propósito: aparece a faixa vermelha, \"CPF inválido\". Corrijo e salvo. "
                + "Voltou para o menu com a mensagem de sucesso, e o Pedro aparece em \"Últimos cadastrados\".");
        clicarBotao("Salvar paciente");
        pausa(2200);
        clicar(campo(1));
        apagarUltimo(1);
        digitar(1, "5", 120);
        pausa(500);
        clicarBotao("Salvar paciente");
        pausa(4000);
        fala(FELIPE, "Se eu tentar cadastrar o mesmo CPF de novo, o sistema recusa. E na busca por CPF, aparece a ficha dele, "
                + "com a situação \"sem senha ativa\". O Pedro agora é o paciente que o Vanderson vai usar na triagem.");
        clicarBotao("Cadastrar novo paciente");
        digitar(0, "Pedro Henrique Lima", 35);
        digitar(1, "52998224725", 45);
        digitar(2, "8", 45);
        digitar(3, "71991112233", 40);
        clicarBotao("Salvar paciente");
        pausa(2200);
        clicar(botaoVoltar());
        clicarBotao("Buscar paciente por CPF");
        digitar(0, "52998224725", 80);
        clicarBotao("Buscar");
        pausa(5000);
    }

    // ================= VANDERSON =================
    private void vanderson() {
        relogio.esperarAte(fimFala);
        irParaPerfil();
        apresentador(VANDERSON);
        camadas(false, false, false);
        fala(VANDERSON, "Oi, eu sou o Vanderson, e a minha parte é a Enfermagem, a US02: classificar o paciente e gerar a senha. "
                + "As quatro subtarefas, nove horas, estão concluídas: o enum Prioridade, a classe Senha, a fila de prioridade com inserção ordenada, "
                + "que foi a mais pesada, com quatro horas, e as telas ENF-01 a ENF-03.");
        apontar(cartaoPerfil("Enfermagem"));
        fala(VANDERSON, "Como vimos na Unidade 1, a fila precisa juntar duas regras: a prioridade e a ordem de chegada. Esta é a implementação. "
                + "Por dentro é um ArrayList, e o método adicionar percorre a fila procurando a primeira senha de prioridade menos urgente que a da nova. "
                + "Para comparar, ele usa o ordinal do enum Prioridade, por isso a ordem de declaração do enum importa: Urgente, Prioritário, Normal. "
                + "Achou, insere naquela posição. Não achou, vai para o final. Quem sai é sempre o primeiro.");
        codigo("FilaPrioridade", "camada de dados · fila de prioridade", new String[] { "public void adicionar(", "public Senha chamarProximo(" },
                "for (int i", "ordinal()", "posicao = i", "senhas.add(posicao", "senhas.remove(0)");
        fala(VANDERSON, "E a Clinica, no método gerarSenha, só deixa emitir se o paciente existe, se a prioridade foi escolhida e se ele ainda não tem senha ativa.");
        codigo("Clinica", "camada de regras de negócio", new String[] { "public Senha gerarSenha(Paciente paciente, Prioridade prioridade, LocalDateTime" },
                "paciente == null", "prioridade == null", "pacienteTemSenhaAtiva(paciente)", "filaAtendimento.adicionar(senha)");
        fala(VANDERSON, "Agora a demonstração. No painel de triagem já aparece a fila dos dados de exemplo: Maria, Urgente, depois o João, Prioritário, e a Ana, Normal.");
        camadas(true, false, false);
        clicar(cartaoPerfil("Enfermagem"));
        apontar(rotulo("Maria Aparecida"));
        apontar(rotulo("João Carlos"));
        apontar(rotulo("Ana Paula"));
        fala(VANDERSON, "Busco o Pedro pelo CPF. Se eu tentar emitir sem escolher a prioridade, o sistema avisa: \"Selecione a classificação de prioridade\".");
        digitar(0, "52998224725", 85);
        clicarBotao("Buscar");
        pausa(900);
        clicarBotao("Emitir senha");
        pausa(1500);
        fala(VANDERSON, "O Pedro tem 8 anos, então escolho Prioritário e emito. Saiu a senha A004. Na fila completa, olhem a posição dele: "
                + "ficou depois do João, que também é Prioritário e chegou antes, e antes da Ana, que é Normal, mesmo ela tendo chegado primeiro. "
                + "As duas regras funcionando juntas.");
        clicarBotao("Prioritário");
        pausa(400);
        clicarBotao("Emitir senha");
        pausa(1200);
        clicarBotao("Ver fila de espera");
        pausa(700);
        apontar(rotulo("João Carlos"));
        apontar(rotulo("Pedro Henrique"));
        apontar(rotulo("Ana Paula"));
        pausa(600);
        fala(VANDERSON, "E se eu tentar emitir outra senha para o Pedro, o sistema recusa, porque ele já tem uma senha ativa.");
        clicarBotao("Voltar ao painel");
        digitar(0, "52998224725", 60);
        clicarBotao("Buscar");
        pausa(500);
        clicarBotao("Prioritário");
        clicarBotao("Emitir senha");
        pausa(1500);
    }

    // ================= DÉBORA =================
    private void debora() {
        relogio.esperarAte(fimFala);
        irParaPerfil();
        apresentador(DEBORA);
        camadas(false, false, false);
        fala(DEBORA, "Olá, eu sou a Débora, e a minha parte é o Médico, a US03: chamar o próximo paciente e finalizar o atendimento. "
                + "São quatro subtarefas, dez horas no Jira, todas concluídas: a chamada do próximo, a finalização, o histórico com pilha, "
                + "que ficou com quatro horas, e as telas MED-01 e MED-02.");
        apontar(cartaoPerfil("Médico"));
        fala(DEBORA, "No código, a Clinica guarda o atendimento em andamento no atributo atendimentoAtual. "
                + "O chamarProximoPaciente recusa se já existe um atendimento em andamento ou se a fila está vazia. "
                + "Se está tudo certo, ele remove o primeiro da fila, muda o status para \"em atendimento\" e guarda a senha. "
                + "Como a fila já está ordenada, quem sai é sempre o de maior prioridade.");
        codigo("Clinica", "camada de regras de negócio", new String[] { "public Senha chamarProximoPaciente(" },
                "atendimentoAtual != null", "filaAtendimento.chamarProximo()", "proxima == null", "Senha.EM_ATENDIMENTO", "atendimentoAtual = proxima");
        fala(DEBORA, "O finalizarAtendimentoAtual só funciona se houver atendimento em andamento, e manda a senha para o histórico.");
        codigo("Clinica", "camada de regras de negócio", new String[] { "public Senha finalizarAtendimentoAtual(" },
                "atendimentoAtual == null", "historico.registrar(finalizada)", "atendimentoAtual = null");
        fala(DEBORA, "O histórico é uma Stack, a pilha do Java. O método registrar muda o status para finalizado, grava a data e a hora e empilha com o push. "
                + "Como é LIFO, o último atendimento fica no topo, e a listagem percorre do topo para a base, devolvendo uma cópia, para não expor a estrutura interna.");
        codigo("HistoricoAtendimentos", "camada de dados · pilha (Stack)", new String[] { "public void registrar(", "public ArrayList<Senha> listarMaisRecentesPrimeiro(" },
                "Senha.FINALIZADO", "setFinalizadoEm", "push(senha)", "for (int i = atendimentosFinalizados", "return lista");
        fala(DEBORA, "Na demonstração, a tela mostra quatro pacientes na fila e nenhum em atendimento. Clico em \"Chamar próximo paciente\".");
        camadas(true, false, false);
        clicar(cartaoPerfil("Médico"));
        pausa(1500);
        clicarBotao("Chamar próximo paciente");
        pausa(800);
        fala(DEBORA, "Foi chamada a Maria, a Urgente, senha A001. Agora, se eu voltar para a tela anterior, o botão de chamar deixou de existir. "
                + "No lugar dele aparece \"Ver atendimento em andamento\". É a regra: só se chama outro paciente depois de finalizar.");
        pausa(1800);
        clicar(botaoVoltar());
        apontar(botao("Ver atendimento em andamento"));
        pausa(1200);
        fala(DEBORA, "Finalizo. Volta para a fila com a confirmação de que foi registrado no histórico. "
                + "Chamo o próximo, que é o João, e finalizo também. O João fica no topo da pilha, por cima da Maria, e o Vinícius vai mostrar isso no histórico.");
        clicarBotao("Ver atendimento em andamento");
        pausa(700);
        clicarBotao("Finalizar atendimento");
        pausa(1800);
        clicarBotao("Chamar próximo paciente");
        pausa(900);
        clicarBotao("Finalizar atendimento");
        pausa(1600);
    }

    // ================= VINÍCIUS =================
    private void vinicius() {
        relogio.esperarAte(fimFala);
        irParaPerfil();
        apresentador(VINICIUS);
        camadas(false, false, false);
        fala(VINICIUS, "Oi, eu sou o Vinícius, e a minha parte é o Administrador, a US04, além da integração dos perfis e da documentação. "
                + "As quatro subtarefas somam dez horas e estão concluídas: a listagem de pacientes, a listagem do histórico, a integração dos perfis e o relatório.");
        apontar(cartaoPerfil("Administrador"));
        fala(VINICIUS, "O administrador só consulta, e ele consulta as três estruturas através da Clinica. "
                + "No painel geral aparecem os totais: cinco pacientes, dois na fila e dois atendidos.");
        camadas(true, true, true);
        clicar(cartaoPerfil("Administrador"));
        apontar(botao("Pacientes"));
        pausa(800);
        fala(VINICIUS, "Em Pacientes, a lista percorre o ArrayList, e o filtro funciona em tempo real por nome ou CPF. "
                + "Em Fila, aparecem os que ainda esperam: Pedro e Ana, nessa ordem. "
                + "E em Histórico, a pilha, do topo para a base: o João, marcado como \"Último\", e depois a Maria. "
                + "O administrador não insere, não remove e não altera nada, só lê.");
        clicarBotao("Pacientes");
        digitar(0, "mar", 220);
        pausa(1800);
        clicarBotao("Fila");
        pausa(2500);
        clicarBotao("Histórico");
        pausa(600);
        apontar(rotulo("Último"));
        pausa(1500);
        fala(VINICIUS, "A integração dos perfis está na JanelaPrincipal. Ela usa um CardLayout para alternar entre as treze telas numa janela só, "
                + "e cada tela é registrada pelo código do diagrama de navegação, como REC-01 ou ADM-02. "
                + "As telas só conhecem a interface Navegador e só falam com a Clinica. "
                + "Nenhuma regra de negócio está nas telas, e isso mantém as três camadas separadas: dados, regras de negócio e interface.");
        codigo("JanelaPrincipal", "camada de interface · navegação", new String[] { "private void registrar(String codigo", "public void ir(String tela" },
                "telas.put(codigo, tela)", "area.add(tela, codigo)", "destino.exibir(dados)", "cartas.show(area, tela)");
        fala(VINICIUS, "Na tela inicial, cada perfil só vê as opções da sua função. E o botão de dados de exemplo só funciona com o sistema vazio: "
                + "se eu clicar de novo, o sistema recusa.");
        camadas(true, true, false);
        clicar(botaoVoltar());
        clicarBotao("Carregar dados de exemplo");
        pausa(1800);
        fala(VINICIUS, "Para validar as regras, temos a classe TesteRegras, com trinta e sete verificações automáticas das camadas de dados e de negócio. "
                + "Resultado: trinta e sete verificações, nenhuma falha. A interface foi validada manualmente, pelo roteiro do relatório.");
        rodarTestes();
        fala(VINICIUS, "Para fechar. Foram trinta e oito horas no Jira: nove para o Felipe, nove para o Vanderson, dez para a Débora e dez para mim. "
                + "A entrega tem o código-fonte, o executável ClinicaPopular.jar, os scripts de compilação e de testes e o relatório. "
                + "No relatório, os capítulos um a três mantêm o projeto da Unidade 1, o quatro documenta a implementação com trechos de código, "
                + "o cinco traz as orientações de uso com capturas de tela e o seis traz as conclusões e os trabalhos futuros, "
                + "como persistir os dados e trocar a lista ordenada por um heap. O backlog está no Apêndice A e este vídeo, no Apêndice B. Obrigado, professor!");
        edt(new Runnable() {
            public void run() {
                lateral.apresentador(null);
                lateral.mostrarFim();
            }
        });
        pausa(1000);
    }

    // ---------------------------------------------------------------- terminal com os testes reais
    private void rodarTestes() {
        edt(new Runnable() {
            public void run() {
                lateral.mostrarTerminal();
            }
        });
        pausa(800);
        escrever("$ ");
        for (char ch : "sh testar.sh".toCharArray()) {
            escrever(String.valueOf(ch));
            pausa(95);
        }
        escrever("\n");
        pausa(700);
        try {
            File jar = new File(ModoDemo.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            ProcessBuilder pb = new ProcessBuilder(System.getProperty("java.home") + File.separator + "bin" + File.separator + "java",
                    "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-cp", jar.getPath(), "TesteRegras");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), Charset.forName("UTF-8")));
            String linha;
            int n = 0;
            while ((linha = br.readLine()) != null) {
                escrever(linha + "\n");
                pausa(linha.startsWith("ok") ? 260 : 600);
                n++;
            }
            p.waitFor();
            if (n == 0) {
                escrever("(nenhuma saída)\n");
            }
        } catch (Exception e) {
            escrever("Não foi possível executar TesteRegras a partir daqui: " + e.getMessage() + "\n");
        }
        pausa(5000);
    }

    private void escrever(final String s) {
        edt(new Runnable() {
            public void run() {
                lateral.escreverTerminal(s);
            }
        });
    }
}
