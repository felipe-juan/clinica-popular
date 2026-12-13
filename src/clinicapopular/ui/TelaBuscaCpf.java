package clinicapopular.ui;

import clinicapopular.dados.Paciente;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JPanel;

public class TelaBuscaCpf extends TelaBase {
    private final CampoTexto campoCpf = new CampoTexto("000.000.000-00", CampoTexto.Mascara.CPF);
    private final Pilha resultado = new Pilha();

    public TelaBuscaCpf(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Recepção · Buscar por CPF", Telas.REC_01));
        BotaoArredondado buscar = BotaoArredondado.primario("Buscar");
        buscar.setPreferredSize(new Dimension(84, 40));
        buscar.addActionListener(e -> buscar());
        campoCpf.addActionListener(e -> buscar());
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        linha.add(campoCpf, BorderLayout.CENTER);
        linha.add(buscar, BorderLayout.EAST);
        corpo.adicionar(linha);
        corpo.adicionar(resultado, 12);
    }

    private void buscar() {
        resultado.limpar();
        ocultarAviso();
        Paciente p = clinica.buscarPorCpf(campoCpf.getText());
        if (p == null) {
            mostrarAviso("Paciente não encontrado para o CPF informado.", true);
        } else {
            Cartao ficha = new Cartao(14);
            ficha.adicionar(Componentes.secao("Ficha do paciente"));
            JPanel identificacao = new JPanel(new BorderLayout(10, 0));
            identificacao.setOpaque(false);
            identificacao.add(Componentes.avatar(p, 40), BorderLayout.WEST);
            Pilha nomes = new Pilha();
            nomes.adicionar(Componentes.texto(p.getNome(), 14f, Font.BOLD, Tema.TEXTO));
            nomes.adicionar(Componentes.texto(Formato.anos(p), 11.5f, Font.PLAIN, Tema.TEXTO_SUAVE), 2);
            identificacao.add(nomes, BorderLayout.CENTER);
            ficha.adicionar(identificacao, 10);
            ficha.adicionar(Componentes.colunas(2, 8, Componentes.caixaInfo("CPF", p.getCpf()),
                    Componentes.caixaInfo("Telefone", p.getTelefone())), 12);
            String situacao = clinica.pacienteTemSenhaAtiva(p) ? "Com senha ativa" : "Sem senha ativa";
            ficha.adicionar(Componentes.colunas(2, 8, Componentes.caixaInfo("Id", String.valueOf(p.getId())),
                    Componentes.caixaInfo("Situação", situacao)), 8);
            resultado.adicionar(ficha);
        }
        resultado.revalidate();
        resultado.repaint();
    }

    protected void aoExibir(Object dados) {
        campoCpf.setText("");
        resultado.limpar();
        campoCpf.requestFocusInWindow();
    }
}
