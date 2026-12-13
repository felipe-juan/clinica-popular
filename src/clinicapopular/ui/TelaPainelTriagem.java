package clinicapopular.ui;

import clinicapopular.dados.Paciente;
import clinicapopular.dados.Senha;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;

public class TelaPainelTriagem extends TelaBase {
    private final CampoTexto campoCpf = new CampoTexto("Buscar por CPF...", CampoTexto.Mascara.CPF);

    public TelaPainelTriagem(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Enfermagem", Telas.PERFIL));
        campoCpf.addActionListener(e -> buscar());
    }

    private void buscar() {
        Paciente p = clinica.buscarPorCpf(campoCpf.getText());
        if (p == null) {
            mostrarAviso("Paciente não encontrado. Cadastre na recepção primeiro.", true);
        } else {
            nav.ir(Telas.ENF_02, p);
        }
    }

    protected void aoExibir(Object dados) {
        campoCpf.setText("");
        corpo.limpar();
        BotaoArredondado buscar = BotaoArredondado.primario("Buscar");
        buscar.setPreferredSize(new Dimension(84, 40));
        buscar.addActionListener(e -> buscar());
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        linha.add(campoCpf, BorderLayout.CENTER);
        linha.add(buscar, BorderLayout.EAST);
        Cartao busca = new Cartao(14);
        busca.adicionar(Componentes.secao("Buscar paciente para triagem"));
        busca.adicionar(linha, 10);
        corpo.adicionar(busca);

        List<Senha> fila = clinica.listarFila();
        JButton verTudo = Componentes.link("Ver tudo →", Tema.AZUL);
        verTudo.addActionListener(e -> nav.ir(Telas.ENF_03));
        JPanel titulo = new JPanel(new BorderLayout());
        titulo.setOpaque(false);
        titulo.add(Componentes.secao("Fila de espera (" + fila.size() + ")"), BorderLayout.WEST);
        titulo.add(verTudo, BorderLayout.EAST);
        corpo.adicionar(titulo, 16);
        if (fila.isEmpty()) {
            corpo.adicionar(Componentes.texto("Fila vazia.", 12f, java.awt.Font.PLAIN, Tema.TEXTO_SUAVE), 8);
        }
        for (int i = 0; i < fila.size() && i < 3; i++) {
            Senha s = fila.get(i);
            corpo.adicionar(Componentes.linhaSenha(s, "#" + (i + 1),
                    Formato.anos(s.getPaciente()) + " · " + Formato.tempoChegada(s), null), 8);
        }
    }
}
