package confeitaria.cli;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Adaptador de entrada/saída do console. Centraliza a leitura validada e a
 * formatação em pt-BR para que os comandos não dependam diretamente de
 * {@link Scanner} nem de {@code System.out}.
 */
public class Terminal {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    private final Scanner scanner = new Scanner(System.in);

    public void imprimir(String texto) {
        System.out.println(texto);
    }

    public void imprimir() {
        System.out.println();
    }

    public void printf(String formato, Object... argumentos) {
        System.out.printf(LOCALE_BR, formato, argumentos);
    }

    public String lerLinha(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Entrada encerrada. Até logo!");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public String lerObrigatorio(String prompt) {
        while (true) {
            String valor = lerLinha(prompt);
            if (!valor.isEmpty()) {
                return valor;
            }
            imprimir("  Campo obrigatório.");
        }
    }

    public boolean lerSimNao(String prompt, boolean padrao) {
        String entrada = lerLinha(prompt).toLowerCase(LOCALE_BR);
        if (entrada.isEmpty()) {
            return padrao;
        }
        return entrada.startsWith("s");
    }

    public int lerInteiro(String prompt, int minimo, int maximo) {
        while (true) {
            String entrada = lerLinha(prompt);
            try {
                int valor = Integer.parseInt(entrada);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
            } catch (NumberFormatException ignored) {
                // trata como entrada inválida
            }
            imprimir("  Entrada inválida. Informe um número entre " + minimo + " e " + maximo + ".");
        }
    }

    public BigDecimal lerDecimal(String prompt, BigDecimal minimo) {
        while (true) {
            String entrada = lerLinha(prompt).replace(',', '.');
            try {
                BigDecimal valor = new BigDecimal(entrada);
                if (valor.compareTo(minimo) >= 0) {
                    return valor;
                }
            } catch (NumberFormatException ignored) {
                // trata como entrada inválida
            }
            imprimir("  Valor inválido. Informe um número maior ou igual a " + minimo + ".");
        }
    }

    public LocalDate lerData(String prompt, LocalDate padrao) {
        while (true) {
            String entrada = lerLinha(prompt + " (yyyy-MM-dd, Enter para " + padrao + "): ");
            if (entrada.isEmpty()) {
                return padrao;
            }
            try {
                LocalDate data = LocalDate.parse(entrada, FORMATO_DATA);
                if (data.isBefore(LocalDate.now())) {
                    imprimir("  Observação: a data informada está no passado.");
                }
                return data;
            } catch (DateTimeParseException e) {
                imprimir("  Data inválida. Use o formato yyyy-MM-dd.");
            }
        }
    }

    public <E> E escolherDaLista(String titulo, List<E> valores, Function<E, String> rotulo) {
        imprimir(titulo + ":");
        for (int i = 0; i < valores.size(); i++) {
            printf("  %d - %s%n", i + 1, rotulo.apply(valores.get(i)));
        }
        int opcao = lerInteiro("Escolha: ", 1, valores.size());
        return valores.get(opcao - 1);
    }

    public String moeda(BigDecimal valor) {
        return String.format(LOCALE_BR, "R$ %,.2f", valor.doubleValue());
    }
}
