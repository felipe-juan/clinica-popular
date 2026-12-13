package clinicapopular.dados;

public class Paciente {
    private int id;
    private String nome;
    private String cpf;
    private int idade;
    private String telefone;

    public Paciente(int id, String nome, String cpf, int idade, String telefone) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.idade = idade;
        this.telefone = telefone;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public int getIdade() {
        return idade;
    }

    public String getTelefone() {
        return telefone;
    }

    public String toString() {
        return "Paciente " + id + " - " + nome + " (CPF: " + cpf + ", " + idade + " anos)";
    }
}
