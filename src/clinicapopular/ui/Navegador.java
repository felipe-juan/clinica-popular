package clinicapopular.ui;

import clinicapopular.negocio.Clinica;

public interface Navegador {
    void ir(String tela, Object dados);

    Clinica getClinica();

    default void ir(String tela) {
        ir(tela, null);
    }
}
