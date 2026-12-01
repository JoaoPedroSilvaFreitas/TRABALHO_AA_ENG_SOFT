package confeitaria.cli;

import confeitaria.produtos.catalogo.Bolo;
import confeitaria.produtos.catalogo.CatalogoSaboresFactory;
import confeitaria.produtos.catalogo.CentoDoce;
import confeitaria.produtos.catalogo.Cobertura;
import confeitaria.produtos.catalogo.Encomenda;
import confeitaria.produtos.catalogo.ItemEncomenda;
import confeitaria.produtos.catalogo.Massa;
import confeitaria.produtos.catalogo.Recheio;
import confeitaria.produtos.catalogo.Torta;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MontadorItemFactoryTest {

    private MontadorItemFactory factoryComRoteiro(String roteiro) {
        Terminal terminal = new Terminal(
                new ByteArrayInputStream(roteiro.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(new ByteArrayOutputStream()));
        return new MontadorItemFactory(terminal, new CatalogoSaboresFactory());
    }

    @Test
    void deveMontarBoloPeloRoteiroDePerguntas() {
        MontadorItemFactory factory = factoryComRoteiro(
                "1\n1\n1\n1\n1\n1\nn\n0\nn\n");

        ItemEncomenda item = factory.montarItemOuEncomenda();

        assertTrue(item instanceof Bolo);
        Bolo bolo = (Bolo) item;
        assertEquals(Massa.BRANCA, bolo.getMassa());
        assertEquals(1, bolo.getRecheios().size());
        assertEquals(Recheio.ABACAXI, bolo.getRecheios().get(0));
        assertEquals(Cobertura.BRIGADEIRO, bolo.getCobertura());
        assertEquals(0, bolo.calcularPreco().compareTo(new BigDecimal("120.00")));
    }

    @Test
    void deveAplicarAcrescimoViaDecorator() {
        MontadorItemFactory factory = factoryComRoteiro(
                "1\n1\n1\n1\n1\n1\nn\n1\n0\nn\n");

        ItemEncomenda item = factory.montarItemOuEncomenda();

        assertEquals(0, item.calcularPreco().compareTo(new BigDecimal("138.00")));
        assertTrue(item.getDescricao().contains("Morango"));
    }

    @Test
    void deveMontarCentoDeDoces() {
        MontadorItemFactory factory = factoryComRoteiro(
                "3\n2\n1\nn\nn\n");

        ItemEncomenda item = factory.montarItemOuEncomenda();

        assertTrue(item instanceof CentoDoce);
        CentoDoce cento = (CentoDoce) item;
        assertEquals(2, cento.getQuantidadeCentos());
        assertEquals("Beijinho", cento.getSabores().get(0).getNome());
        assertEquals(0, cento.calcularPreco().compareTo(new BigDecimal("220.00")));
    }

    @Test
    void deveMontarEncomendaCompostaPorBoloETorta() {
        MontadorItemFactory factory = factoryComRoteiro(
                "1\n1\n1\n1\n1\n1\nn\n0\ns\n"
                        + "2\n1\n1\n1\n1\nn\n0\nn\n");

        ItemEncomenda item = factory.montarItemOuEncomenda();

        assertTrue(item instanceof Encomenda);
        Encomenda encomenda = (Encomenda) item;
        assertEquals(2, encomenda.getItens().size());
        assertTrue(encomenda.getItens().get(0) instanceof Bolo);
        assertTrue(encomenda.getItens().get(1) instanceof Torta);
        assertEquals(0, encomenda.calcularPreco().compareTo(new BigDecimal("186.50")));
    }
}
