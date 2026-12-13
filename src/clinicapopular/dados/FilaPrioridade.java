package clinicapopular.dados;

import java.util.ArrayList;

public class FilaPrioridade {
    private ArrayList<Senha> senhas;

    public FilaPrioridade() {
        senhas = new ArrayList<Senha>();
    }

    public void adicionar(Senha nova) {
        int posicao = senhas.size();
        for (int i = 0; i < senhas.size(); i++) {
            if (senhas.get(i).getPrioridade().ordinal() > nova.getPrioridade().ordinal()) {
                posicao = i;
                break;
            }
        }
        senhas.add(posicao, nova);
    }

    public Senha chamarProximo() {
        if (senhas.isEmpty()) {
            return null;
        }
        return senhas.remove(0);
    }

    public Senha consultarProximo() {
        if (senhas.isEmpty()) {
            return null;
        }
        return senhas.get(0);
    }

    public boolean contemPaciente(Paciente paciente) {
        for (int i = 0; i < senhas.size(); i++) {
            if (senhas.get(i).getPaciente() == paciente) {
                return true;
            }
        }
        return false;
    }

    public int contarPorPrioridade(Prioridade prioridade) {
        int total = 0;
        for (int i = 0; i < senhas.size(); i++) {
            if (senhas.get(i).getPrioridade() == prioridade) {
                total++;
            }
        }
        return total;
    }

    public boolean estaVazia() {
        return senhas.isEmpty();
    }

    public int tamanho() {
        return senhas.size();
    }

    public ArrayList<Senha> listarTodas() {
        return new ArrayList<Senha>(senhas);
    }
}
