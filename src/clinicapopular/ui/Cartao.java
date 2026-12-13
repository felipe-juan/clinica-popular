package clinicapopular.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.BorderFactory;

public class Cartao extends PainelArredondado {
    private final Pilha conteudo = new Pilha();

    public Cartao(int margem) {
        super(Tema.BRANCO, Tema.BORDA, 16);
        setBorder(BorderFactory.createEmptyBorder(margem, margem, margem, margem));
        add(conteudo, BorderLayout.CENTER);
    }

    public Cartao adicionar(Component componente) {
        conteudo.adicionar(componente);
        return this;
    }

    public Cartao adicionar(Component componente, int espacoAntes) {
        conteudo.adicionar(componente, espacoAntes);
        return this;
    }
}
