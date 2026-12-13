package clinicapopular.ui;

import clinicapopular.dados.Prioridade;
import clinicapopular.dados.Senha;
import java.awt.Font;
import java.util.List;

public class TelaFilaPrioridade extends TelaBase {
    public TelaFilaPrioridade(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Administrador · Fila de prioridade", Telas.PERFIL));
        definirBarra(new BarraAbas(nav, Telas.ADM_03));
    }

    protected void aoExibir(Object dados) {
        corpo.limpar();
        corpo.adicionar(Componentes.colunas(3, 8, contador(Prioridade.URGENTE), contador(Prioridade.PRIORITARIO),
                contador(Prioridade.NORMAL)));
        List<Senha> fila = clinica.listarFila();
        corpo.adicionar(Componentes.secao("Fila de espera (" + fila.size() + ")"), 16);
        if (fila.isEmpty()) {
            corpo.adicionar(Componentes.texto("Fila vazia.", 12f, Font.PLAIN, Tema.TEXTO_SUAVE), 8);
        }
        for (int i = 0; i < fila.size(); i++) {
            Senha s = fila.get(i);
            corpo.adicionar(Componentes.linhaSenha(s, s.getCodigo(),
                    "Pos. " + (i + 1) + " · " + Formato.tempoChegada(s), null), 8);
        }
    }

    private java.awt.Component contador(Prioridade prioridade) {
        return Componentes.estatistica(String.valueOf(clinica.contarNaFila(prioridade)), prioridade.getRotulo(),
                Tema.corTexto(prioridade), Tema.corFundo(prioridade));
    }
}
