package clinicapopular.ui;

import clinicapopular.dados.Paciente;
import java.awt.Font;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class TelaListaPacientes extends TelaBase {
    private final CampoTexto campoBusca = new CampoTexto("Buscar por nome ou CPF...", CampoTexto.Mascara.NENHUMA);
    private final JLabel contagem = Componentes.texto(" ", 11f, Font.PLAIN, Tema.TEXTO_SUAVE);
    private final Pilha lista = new Pilha();

    public TelaListaPacientes(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Administrador · Pacientes", Telas.PERFIL));
        definirBarra(new BarraAbas(nav, Telas.ADM_02));
        corpo.adicionar(campoBusca);
        corpo.adicionar(contagem, 10);
        corpo.adicionar(lista, 6);
        campoBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                atualizar();
            }

            public void removeUpdate(DocumentEvent e) {
                atualizar();
            }

            public void changedUpdate(DocumentEvent e) {
                atualizar();
            }
        });
    }

    private void atualizar() {
        lista.limpar();
        List<Paciente> encontrados = clinica.filtrarPacientes(campoBusca.getText());
        contagem.setText(encontrados.size() + (encontrados.size() == 1 ? " paciente encontrado" : " pacientes encontrados"));
        for (Paciente p : encontrados) {
            lista.adicionar(Componentes.linhaPaciente(p, true), 8);
        }
        lista.revalidate();
        lista.repaint();
    }

    protected void aoExibir(Object dados) {
        campoBusca.setText("");
        atualizar();
    }
}
