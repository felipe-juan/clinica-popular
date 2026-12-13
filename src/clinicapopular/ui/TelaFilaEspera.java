package clinicapopular.ui;

import clinicapopular.dados.Senha;
import java.awt.Font;
import java.util.List;

public class TelaFilaEspera extends TelaBase {
    public TelaFilaEspera(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Enfermagem · Fila completa", Telas.ENF_01));
    }

    protected void aoExibir(Object dados) {
        corpo.limpar();
        List<Senha> fila = clinica.listarFila();
        corpo.adicionar(Componentes.secao("Fila completa (" + fila.size() + ")"));
        if (fila.isEmpty()) {
            corpo.adicionar(Componentes.texto("Fila vazia.", 12f, Font.PLAIN, Tema.TEXTO_SUAVE), 8);
        }
        for (int i = 0; i < fila.size(); i++) {
            Senha s = fila.get(i);
            corpo.adicionar(Componentes.linhaSenha(s, s.getCodigo(),
                    Formato.anos(s.getPaciente()) + " · chegada " + s.getHoraChegada(), "Pos. " + (i + 1)), 8);
        }
        BotaoArredondado voltar = BotaoArredondado.secundario("Voltar ao painel");
        voltar.addActionListener(e -> nav.ir(Telas.ENF_01));
        corpo.adicionar(voltar, 16);
    }
}
