package clinicapopular.ui;

import clinicapopular.dados.Senha;
import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.JPanel;

public class TelaHistoricoPilha extends TelaBase {
    public TelaHistoricoPilha(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Administrador · Histórico", Telas.PERFIL));
        definirBarra(new BarraAbas(nav, Telas.ADM_04));
    }

    protected void aoExibir(Object dados) {
        corpo.limpar();
        List<Senha> historico = clinica.listarHistorico();
        JPanel titulo = new JPanel(new BorderLayout());
        titulo.setOpaque(false);
        titulo.add(Componentes.secao("Pilha LIFO · " + historico.size() + (historico.size() == 1 ? " registro" : " registros")),
                BorderLayout.WEST);
        titulo.add(Componentes.texto("● Mais recente primeiro", 10.5f, Font.BOLD, Tema.SUCESSO), BorderLayout.EAST);
        corpo.adicionar(titulo);
        if (historico.isEmpty()) {
            corpo.adicionar(Componentes.texto("Nenhum atendimento finalizado ainda.", 12f, Font.PLAIN,
                    Tema.TEXTO_SUAVE), 10);
        }
        for (int i = 0; i < historico.size(); i++) {
            Senha s = historico.get(i);
            corpo.adicionar(Componentes.linhaSenha(s, s.getCodigo(),
                    Formato.anos(s.getPaciente()) + " · " + s.getFinalizadoEm().format(Formato.DATA_HORA),
                    i == 0 ? "Último · Concluído" : "Concluído"), 8);
        }
    }
}
