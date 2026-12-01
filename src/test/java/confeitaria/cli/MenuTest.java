package confeitaria.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    private final ByteArrayOutputStream saida = new ByteArrayOutputStream();
    private final Terminal terminal = new Terminal(
            new ByteArrayInputStream(new byte[0]), new PrintStream(saida));

    @Test
    void deveExecutarComandoRegistrado() {
        int[] executado = {0};
        Menu menu = new Menu(terminal);
        menu.registrar(1, "Um", () -> executado[0] = 1);
        menu.registrar(2, "Dois", () -> executado[0] = 2);

        menu.executar(2);

        assertEquals(2, executado[0]);
    }

    @Test
    void deveAvisarQuandoOpcaoNaoExiste() {
        Menu menu = new Menu(terminal);
        menu.registrar(1, "Um", () -> { });

        menu.executar(99);

        assertTrue(saida.toString().contains("Opção inválida."));
    }

    @Test
    void deveCalcularMaiorIdEImprimirNaOrdemComSairNoFinal() {
        Menu menu = new Menu(terminal);
        menu.registrar(2, "Dois", () -> { });
        menu.registrar(0, "Sair", () -> { });
        menu.registrar(1, "Um", () -> { });

        assertEquals(2, menu.idMaximo());
        menu.imprimir();

        String texto = saida.toString();
        assertTrue(texto.indexOf(" 1 - Um") < texto.indexOf(" 2 - Dois"));
        assertTrue(texto.indexOf(" 2 - Dois") < texto.indexOf(" 0 - Sair"));
    }
}
