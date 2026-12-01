package confeitaria.cli;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry simples de comandos do menu. Cada opção é um {@link Runnable}
 * registrado pelo id, o que elimina o switch de navegação mantendo a CLI
 * enxuta.
 */
public class Menu {

    private final Terminal terminal;
    private final Map<Integer, Opcao> opcoes = new LinkedHashMap<>();

    public Menu(Terminal terminal) {
        this.terminal = terminal;
    }

    public void registrar(int id, String descricao, Runnable acao) {
        opcoes.put(id, new Opcao(id, descricao, acao));
    }

    public void imprimir() {
        List<Integer> ids = new ArrayList<>(opcoes.keySet());
        ids.sort(Comparator.comparingInt(id -> id == 0 ? Integer.MAX_VALUE : id));
        for (Integer id : ids) {
            Opcao opcao = opcoes.get(id);
            terminal.printf("%2d - %s%n", opcao.id, opcao.descricao);
        }
    }

    public void executar(int id) {
        Opcao opcao = opcoes.get(id);
        if (opcao == null) {
            terminal.imprimir("Opção inválida.");
            return;
        }
        opcao.acao.run();
    }

    public int idMaximo() {
        int maior = 0;
        for (Integer id : opcoes.keySet()) {
            if (id > maior) {
                maior = id;
            }
        }
        return maior;
    }

    private static final class Opcao {

        private final int id;
        private final String descricao;
        private final Runnable acao;

        private Opcao(int id, String descricao, Runnable acao) {
            this.id = id;
            this.descricao = descricao;
            this.acao = acao;
        }
    }
}
