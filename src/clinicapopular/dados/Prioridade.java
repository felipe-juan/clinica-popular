package clinicapopular.dados;

public enum Prioridade {
    URGENTE("Urgente"),
    PRIORITARIO("Prioritário"),
    NORMAL("Normal");

    private final String rotulo;

    Prioridade(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String toString() {
        return rotulo;
    }
}
