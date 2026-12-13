package clinicapopular.dados;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Stack;

public class HistoricoAtendimentos {
    private Stack<Senha> atendimentosFinalizados;

    public HistoricoAtendimentos() {
        atendimentosFinalizados = new Stack<Senha>();
    }

    public void registrar(Senha senha) {
        senha.setStatus(Senha.FINALIZADO);
        senha.setFinalizadoEm(LocalDateTime.now());
        atendimentosFinalizados.push(senha);
    }

    public Senha consultarUltimo() {
        if (atendimentosFinalizados.isEmpty()) {
            return null;
        }
        return atendimentosFinalizados.peek();
    }

    public boolean estaVazio() {
        return atendimentosFinalizados.isEmpty();
    }

    public int tamanho() {
        return atendimentosFinalizados.size();
    }

    public ArrayList<Senha> listarMaisRecentesPrimeiro() {
        ArrayList<Senha> lista = new ArrayList<Senha>();
        for (int i = atendimentosFinalizados.size() - 1; i >= 0; i--) {
            lista.add(atendimentosFinalizados.get(i));
        }
        return lista;
    }
}
