package confeitaria.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TerminalTest {

    private Terminal terminal(String entrada) {
        return new Terminal(
                new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(new ByteArrayOutputStream()));
    }

    @Test
    void deveLerInteiroRepetindoEntradaInvalida() {
        Terminal terminal = terminal("abc\n5\n");
        assertEquals(5, terminal.lerInteiro("> ", 1, 10));
    }

    @Test
    void deveLerDecimalAceitandoVirgula() {
        Terminal terminal = terminal("3,50\n");
        assertEquals(new BigDecimal("3.50"), terminal.lerDecimal("> ", BigDecimal.ZERO));
    }

    @Test
    void deveLerSimNaoUsandoPadraoQuandoVazio() {
        Terminal terminal = terminal("\nn\n");
        assertTrue(terminal.lerSimNao("? ", true));
        assertFalse(terminal.lerSimNao("? ", true));
    }

    @Test
    void deveLerDataOuUsarPadrao() {
        LocalDate padrao = LocalDate.of(2026, 12, 10);
        Terminal terminal = terminal("\n2026-12-25\n");
        assertEquals(padrao, terminal.lerData("data", padrao));
        assertEquals(LocalDate.of(2026, 12, 25), terminal.lerData("data", padrao));
    }

    @Test
    void deveEscolherDaListaEFormatarMoeda() {
        Terminal terminal = terminal("2\n");
        assertEquals("b", terminal.escolherDaLista("letras", List.of("a", "b"), s -> s));
        assertEquals("R$ 1.234,50", terminal.moeda(new BigDecimal("1234.50")));
    }

    @Test
    void deveLancarExcecaoQuandoEntradaEncerra() {
        Terminal terminal = terminal("");
        assertThrows(Terminal.EntradaEncerradaException.class, () -> terminal.lerLinha("> "));
    }
}
