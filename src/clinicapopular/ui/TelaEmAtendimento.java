package clinicapopular.ui;

import clinicapopular.dados.Senha;
import clinicapopular.negocio.RegraNegocioException;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.JPanel;

public class TelaEmAtendimento extends TelaBase {
    public TelaEmAtendimento(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Médico · Em atendimento", Telas.MED_01));
    }

    protected void aoExibir(Object dados) {
        corpo.limpar();
        corpo.adicionar(Componentes.colunas(2, 10,
                Componentes.estatistica(String.valueOf(clinica.totalNaFila()), "Na fila", Tema.AZUL, Tema.BRANCO),
                Componentes.estatistica(String.valueOf(clinica.totalEmAtendimento()), "Em atendimento", Tema.TEXTO,
                        Tema.BRANCO)));
        Senha atual = clinica.getAtendimentoAtual();
        if (atual == null) {
            mostrarAviso("Nenhum atendimento em andamento.", true);
            BotaoArredondado voltar = BotaoArredondado.secundario("Voltar à fila");
            voltar.addActionListener(e -> nav.ir(Telas.MED_01));
            corpo.adicionar(voltar, 12);
            return;
        }
        Cartao cartao = new Cartao(14);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(Componentes.texto("● EM ATENDIMENTO", 11f, Font.BOLD, Tema.AZUL), BorderLayout.WEST);
        topo.add(Componentes.direita(new Chip(atual.getCodigo(), Tema.AZUL_CLARO, Tema.AZUL)), BorderLayout.EAST);
        cartao.adicionar(topo);
        JPanel identificacao = new JPanel(new BorderLayout(10, 0));
        identificacao.setOpaque(false);
        identificacao.add(Componentes.avatar(atual.getPaciente(), 42), BorderLayout.WEST);
        Pilha nomes = new Pilha();
        nomes.adicionar(Componentes.texto(atual.getPaciente().getNome(), 15f, Font.BOLD, Tema.TEXTO));
        nomes.adicionar(Componentes.texto(Formato.anos(atual.getPaciente()), 11.5f, Font.PLAIN, Tema.TEXTO_SUAVE), 2);
        identificacao.add(nomes, BorderLayout.CENTER);
        cartao.adicionar(identificacao, 12);
        cartao.adicionar(Componentes.colunas(2, 8,
                Componentes.caixaInfo("Prioridade", Componentes.chipPrioridade(atual.getPrioridade())),
                Componentes.caixaInfo("Chegada", atual.getHoraChegada())), 12);
        BotaoArredondado finalizar = BotaoArredondado.escuro("Finalizar atendimento");
        finalizar.addActionListener(e -> finalizar());
        cartao.adicionar(finalizar, 14);
        corpo.adicionar(cartao, 12);

        corpo.adicionar(Componentes.secao("Próximos na fila"), 16);
        List<Senha> fila = clinica.listarFila();
        if (fila.isEmpty()) {
            corpo.adicionar(Componentes.texto("Nenhum paciente aguardando.", 12f, Font.PLAIN, Tema.TEXTO_SUAVE), 8);
        }
        for (Senha s : fila) {
            corpo.adicionar(Componentes.linhaSenha(s, s.getCodigo(),
                    Formato.anos(s.getPaciente()) + " · " + Formato.tempoChegada(s), null), 8);
        }
    }

    private void finalizar() {
        try {
            Senha finalizada = clinica.finalizarAtendimentoAtual();
            nav.ir(Telas.MED_01, "Atendimento <b>" + finalizada.getCodigo() + "</b> de " + finalizada.getPaciente().getNome()
                    + " finalizado e registrado no histórico.");
        } catch (RegraNegocioException ex) {
            mostrarAviso(ex.getMessage(), true);
        }
    }
}
