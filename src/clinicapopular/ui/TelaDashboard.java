package clinicapopular.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

public class TelaDashboard extends TelaBase {
    public TelaDashboard(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Administrador", Telas.PERFIL));
        definirBarra(new BarraAbas(nav, Telas.ADM_01));
    }

    protected void aoExibir(Object dados) {
        corpo.limpar();
        corpo.adicionar(Componentes.colunas(3, 8,
                Componentes.estatistica(String.valueOf(clinica.totalPacientes()), "Pacientes", Tema.AZUL,
                        Tema.AZUL_CLARO),
                Componentes.estatistica(String.valueOf(clinica.totalNaFila()), "Na fila", new Color(0xC25E00),
                        new Color(0xFFF1CC)),
                Componentes.estatistica(String.valueOf(clinica.totalAtendidos()), "Atendidos", new Color(0x1B8A3F),
                        new Color(0xE0F5E6))));
        corpo.adicionar(Componentes.secao("Acompanhamento"), 18);
        corpo.adicionar(atalho("Pacientes cadastrados", "Lista ArrayList · " + clinica.totalPacientes() + " registros",
                Telas.ADM_02), 8);
        corpo.adicionar(atalho("Fila de espera", "Fila de prioridade · " + clinica.totalNaFila() + " aguardando",
                Telas.ADM_03), 8);
        corpo.adicionar(atalho("Histórico de atendimentos", "Pilha LIFO · " + clinica.totalAtendidos() + " registros",
                Telas.ADM_04), 8);
    }

    private PainelArredondado atalho(String titulo, String subtitulo, String destino) {
        PainelArredondado cartao = new PainelArredondado(Tema.BRANCO, Tema.BORDA, 14);
        cartao.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 12, 14));
        Pilha textos = new Pilha();
        textos.adicionar(Componentes.texto(titulo, 13f, Font.BOLD, Tema.TEXTO));
        textos.adicionar(Componentes.texto(subtitulo, 11f, Font.PLAIN, Tema.TEXTO_SUAVE), 2);
        cartao.add(textos, BorderLayout.CENTER);
        cartao.add(Componentes.texto("›", 22f, Font.PLAIN, Tema.TEXTO_SUAVE), BorderLayout.EAST);
        Componentes.tornarClicavel(cartao, () -> nav.ir(destino));
        return cartao;
    }
}
