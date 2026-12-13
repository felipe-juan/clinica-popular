package clinicapopular.ui;

import clinicapopular.dados.Paciente;

public class TelaMenuRecepcao extends TelaBase {
    public TelaMenuRecepcao(Navegador nav) {
        super(nav, Cabecalho.padrao(nav, "Recepção", Telas.PERFIL));
    }

    protected void aoExibir(Object dados) {
        if (dados instanceof String) {
            mostrarAviso((String) dados, false);
        }
        corpo.limpar();
        BotaoArredondado novo = BotaoArredondado.primario("Cadastrar novo paciente");
        novo.addActionListener(e -> nav.ir(Telas.REC_02));
        BotaoArredondado buscar = BotaoArredondado.secundario("Buscar paciente por CPF");
        buscar.addActionListener(e -> nav.ir(Telas.REC_03));
        Cartao acoes = new Cartao(14);
        acoes.adicionar(Componentes.secao("Ações rápidas"));
        acoes.adicionar(novo, 10);
        acoes.adicionar(buscar, 8);
        corpo.adicionar(acoes);

        Cartao ultimos = new Cartao(14);
        ultimos.adicionar(Componentes.secao("Últimos cadastrados"));
        if (clinica.totalPacientes() == 0) {
            ultimos.adicionar(Componentes.texto("Nenhum paciente cadastrado ainda.", 12f, java.awt.Font.PLAIN,
                    Tema.TEXTO_SUAVE), 10);
        }
        for (Paciente p : clinica.ultimosCadastrados(3)) {
            ultimos.adicionar(Componentes.linhaPaciente(p, false), 8);
        }
        corpo.adicionar(ultimos, 12);
    }
}
