package clinicapopular.ui;

import clinicapopular.dados.Prioridade;
import java.awt.Color;
import java.awt.Font;

public final class Tema {
    public static final Color AZUL = new Color(0x1E5EFF);
    public static final Color AZUL_CLARO = new Color(0xE3ECFF);
    public static final Color FUNDO = new Color(0xF4F6FB);
    public static final Color BRANCO = Color.WHITE;
    public static final Color BORDA = new Color(0xE2E7F0);
    public static final Color TEXTO = new Color(0x1B2540);
    public static final Color TEXTO_SUAVE = new Color(0x7B879C);
    public static final Color ESCURO = new Color(0x1B2540);
    public static final Color ERRO = new Color(0xC62828);
    public static final Color ERRO_FUNDO = new Color(0xFDECEC);
    public static final Color SUCESSO = new Color(0x1B7A3D);
    public static final Color SUCESSO_FUNDO = new Color(0xE4F6EA);

    private Tema() {
    }

    public static Font fonte(int estilo, float tamanho) {
        return new Font(Font.SANS_SERIF, estilo, 12).deriveFont(estilo, tamanho);
    }

    public static Color corTexto(Prioridade prioridade) {
        switch (prioridade) {
            case URGENTE:
                return new Color(0xD32F2F);
            case PRIORITARIO:
                return new Color(0xC25E00);
            default:
                return new Color(0x1B8A3F);
        }
    }

    public static Color corFundo(Prioridade prioridade) {
        switch (prioridade) {
            case URGENTE:
                return new Color(0xFDE8E8);
            case PRIORITARIO:
                return new Color(0xFFF1CC);
            default:
                return new Color(0xE0F5E6);
        }
    }
}
