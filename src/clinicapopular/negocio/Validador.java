package clinicapopular.negocio;

public final class Validador {
    private Validador() {
    }

    public static String somenteDigitos(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder digitos = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c >= '0' && c <= '9') {
                digitos.append(c);
            }
        }
        return digitos.toString();
    }

    public static boolean cpfValido(String digitos) {
        if (digitos == null || digitos.length() != 11) {
            return false;
        }
        boolean todosIguais = true;
        for (int i = 1; i < 11; i++) {
            if (digitos.charAt(i) != digitos.charAt(0)) {
                todosIguais = false;
            }
        }
        if (todosIguais) {
            return false;
        }
        return calcularDigito(digitos, 9) == digitos.charAt(9) - '0'
                && calcularDigito(digitos, 10) == digitos.charAt(10) - '0';
    }

    private static int calcularDigito(String digitos, int quantidade) {
        int soma = 0;
        for (int i = 0; i < quantidade; i++) {
            soma += (digitos.charAt(i) - '0') * (quantidade + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    public static String formatarCpf(String digitos) {
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-"
                + digitos.substring(9, 11);
    }

    public static String formatarTelefone(String digitos) {
        String ddd = "(" + digitos.substring(0, 2) + ") ";
        if (digitos.length() == 11) {
            return ddd + digitos.substring(2, 7) + "-" + digitos.substring(7);
        }
        return ddd + digitos.substring(2, 6) + "-" + digitos.substring(6);
    }
}
