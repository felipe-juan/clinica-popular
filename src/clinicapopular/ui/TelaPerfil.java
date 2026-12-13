package clinicapopular.ui;

import clinicapopular.negocio.DadosExemplo;
import clinicapopular.negocio.RegraNegocioException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

public class TelaPerfil extends TelaBase {
    public TelaPerfil(Navegador nav) {
        super(nav, Cabecalho.inicial());
        corpo.adicionar(Componentes.secao("Perfil de acesso"));
        corpo.adicionar(cartaoPerfil(Icone.Tipo.PESSOAS, "Recepção", "Cadastro e busca de pacientes", Telas.REC_01), 8);
        corpo.adicionar(cartaoPerfil(Icone.Tipo.CORACAO, "Enfermagem", "Triagem e gestão de fila", Telas.ENF_01), 8);
        corpo.adicionar(cartaoPerfil(Icone.Tipo.PRANCHETA, "Médico", "Consultas e atendimento", Telas.MED_01), 8);
        corpo.adicionar(cartaoPerfil(Icone.Tipo.GRADE, "Administrador", "Dashboard e relatórios", Telas.ADM_01), 8);

        JButton exemplo = Componentes.link("Carregar dados de exemplo", Tema.AZUL);
        exemplo.addActionListener(e -> carregarExemplo());
        JLabel rodape = Componentes.texto("Clínica Popular · Sistema de Gestão v1.0", 11f, Font.PLAIN,
                Tema.TEXTO_SUAVE);
        rodape.setHorizontalAlignment(SwingConstants.CENTER);
        corpo.adicionar(Componentes.colunas(1, 0, exemplo), 18);
        corpo.adicionar(rodape, 6);
    }

    private PainelArredondado cartaoPerfil(Icone.Tipo tipo, String titulo, String subtitulo, String destino) {
        PainelArredondado cartao = new PainelArredondado(Tema.BRANCO, Tema.BORDA, 16);
        cartao.setLayout(new BorderLayout(12, 0));
        cartao.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 14));
        cartao.add(new Icone(tipo, Tema.AZUL, 42).comFundo(Tema.AZUL_CLARO, false), BorderLayout.WEST);
        Pilha textos = new Pilha();
        textos.adicionar(Componentes.texto(titulo, 14f, Font.BOLD, Tema.TEXTO));
        textos.adicionar(Componentes.texto(subtitulo, 11.5f, Font.PLAIN, Tema.TEXTO_SUAVE), 2);
        cartao.add(textos, BorderLayout.CENTER);
        cartao.add(Componentes.texto("›", 24f, Font.PLAIN, Tema.TEXTO_SUAVE), BorderLayout.EAST);
        Componentes.tornarClicavel(cartao, () -> nav.ir(destino));
        return cartao;
    }

    private void carregarExemplo() {
        try {
            DadosExemplo.carregar(clinica);
            mostrarAviso("Dados de exemplo carregados: 4 pacientes cadastrados e 3 senhas na fila.", false);
        } catch (RegraNegocioException e) {
            mostrarAviso(e.getMessage(), true);
        }
    }

    protected void aoExibir(Object dados) {
    }
}
