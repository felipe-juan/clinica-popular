package clinicapopular;

import clinicapopular.negocio.Clinica;
import clinicapopular.ui.JanelaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        boolean demo = false;
        for (String a : args) {
            if (a.equals("--demo")) {
                demo = true;
            }
        }
        final boolean modoDemo = demo;
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
        }
        if (modoDemo) {
            clinicapopular.demo.ModoDemo.iniciar(args);
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Clinica clinica = new Clinica();
                new JanelaPrincipal(clinica).setVisible(true);
            }
        });
    }
}
